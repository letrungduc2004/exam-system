package features.news.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.news.dto.request.CreateNewsCommentRequest;
import com.example.exam_system.features.news.dto.request.CreateNewsDetailRequest;
import com.example.exam_system.features.news.dto.request.CreateNewsRequest;
import com.example.exam_system.features.news.dto.request.UpdateNewsRequest;
import com.example.exam_system.features.news.dto.response.NewsCommentDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsInformationDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsInformationResponse;
import com.example.exam_system.features.news.dto.response.NewsResponse;
import com.example.exam_system.features.news.service.NewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

// Test các API tin tức:
// - GET /news, /news-detail/{id}: public (không cần đăng nhập)
// - Các API còn lại (kể cả GET /news/{id} dành cho trang quản trị): bắt buộc đăng nhập
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class NewsControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private NewsService newsService; // Giả lập kết quả service trả về

    // Phần "information" của multipart: JSON thông tin bài viết
    private MockMultipartFile informationPart(Object request) throws Exception {
        return new MockMultipartFile("information", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(request));
    }

    // Phần "img" của multipart: ảnh bìa bài viết
    private MockMultipartFile imagePart() {
        return new MockMultipartFile("img", "cover.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3});
    }

    private CreateNewsRequest createNewsRequest() {
        return CreateNewsRequest.builder()
                .title("Lịch thi JLPT tháng 12")
                .category("thong-bao")
                .subTitle("Thông tin lịch thi mới nhất")
                .readTime("5 phút")
                .isHero(true)
                .newDetail(List.of(CreateNewsDetailRequest.builder()
                        .header("Thời gian thi")
                        .content("Kỳ thi diễn ra vào Chủ nhật đầu tiên của tháng 12")
                        .build()))
                .build();
    }

    // ===================== GET /news =====================

    @Test
    void getNews_withoutLogin_success() throws Exception {
        // Endpoint public, không truyền bộ lọc -> type, title là null
        NewsResponse news = NewsResponse.builder()
                .publicNewsId(UUID.randomUUID())
                .title("Lịch thi JLPT tháng 12")
                .category("thong-bao")
                .isHero(true)
                .fullName("Lê Trung Đức")
                .build();
        Mockito.when(newsService.getNews(ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(news), PageRequest.of(0, 20), 1));

        mockMvc.perform(MockMvcRequestBuilders.get("/news"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách các news"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].title").value("Lịch thi JLPT tháng 12"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.content[0].isHero").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("data.page.totalElements").value(1));
    }

    @Test
    void getNews_withFilters_passParamsToService() throws Exception {
        Mockito.when(newsService.getNews(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 6), 0));

        mockMvc.perform(MockMvcRequestBuilders.get("/news")
                        .param("type", "meo-thi")
                        .param("title", "JLPT")
                        .param("page", "1")
                        .param("size", "6"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data.content").isEmpty());

        // Controller chuyển đúng bộ lọc và phân trang xuống service
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        Mockito.verify(newsService).getNews(ArgumentMatchers.eq("meo-thi"), ArgumentMatchers.eq("JLPT"), captor.capture());
        Assertions.assertEquals(1, captor.getValue().getPageNumber());
        Assertions.assertEquals(6, captor.getValue().getPageSize());
    }

    // ===================== GET /news-detail/{publicNewsId} =====================

    @Test
    void getNewsDetail_withoutLogin_success() throws Exception {
        UUID id = UUID.randomUUID();
        NewsDetailResponse response = NewsDetailResponse.builder()
                .publicNewsId(id)
                .id(99L)
                .title("Lịch thi JLPT tháng 12")
                .views(6900L)
                .comment(List.of(NewsCommentDetailResponse.builder().fullName("Lê Trung Đức").comment("Cảm ơn ad").build()))
                .build();
        Mockito.when(newsService.getNewsDetail(id)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/news-detail/{publicNewsId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Chi tiết bài tin"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicNewsId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.views").value(6900))
                .andExpect(MockMvcResultMatchers.jsonPath("data.comment[0].comment").value("Cảm ơn ad"))
                // id nội bộ được đánh dấu @JsonIgnore -> không lộ ra ngoài
                .andExpect(MockMvcResultMatchers.jsonPath("data.id").doesNotExist());
    }

    @Test
    void getNewsDetail_newsNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(newsService.getNewsDetail(id)).thenThrow(new AppException(ErrorCode.NEWS_NOT_FOUND));

        mockMvc.perform(MockMvcRequestBuilders.get("/news-detail/{publicNewsId}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.NEWS_NOT_FOUND.getMessage()));
    }

    // ===================== GET /news/{publicNewsId} =====================

    @Test
    @WithMockUser
    void getNewsInformation_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        NewsInformationResponse response = NewsInformationResponse.builder()
                .publicNewsId(id)
                .title("Lịch thi JLPT tháng 12")
                .fullName("Lê Trung Đức")
                .detail(List.of(NewsInformationDetailResponse.builder().newsDetailId(1L).header("Thời gian thi").build()))
                .build();
        Mockito.when(newsService.getNewsInformation(id)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/news/{publicNewsId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Thông tin chi tiết news"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.fullName").value("Lê Trung Đức"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.detail[0].header").value("Thời gian thi"));
    }

    @Test
    void getNewsInformation_withoutLogin_unauthorized() throws Exception {
        // PUBLIC_GET_ENDPOINT chỉ có "/news" (không có /news/**) -> trang quản trị phải đăng nhập
        mockMvc.perform(MockMvcRequestBuilders.get("/news/{publicNewsId}", UUID.randomUUID()))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(newsService);
    }

    // ===================== POST /news (multipart) =====================

    @Test
    @WithMockUser
    void createNews_validRequest_success() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.multipart("/news")
                        .file(imagePart())
                        .file(informationPart(createNewsRequest())))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã tạo news thành công"));

        // Kiểm tra ảnh và thông tin bài viết được truyền đúng xuống service
        ArgumentCaptor<MultipartFile> imgCaptor = ArgumentCaptor.forClass(MultipartFile.class);
        ArgumentCaptor<CreateNewsRequest> requestCaptor = ArgumentCaptor.forClass(CreateNewsRequest.class);
        Mockito.verify(newsService).createNews(imgCaptor.capture(), requestCaptor.capture());
        Assertions.assertEquals("cover.png", imgCaptor.getValue().getOriginalFilename());
        Assertions.assertEquals("Lịch thi JLPT tháng 12", requestCaptor.getValue().getTitle());
        Assertions.assertEquals(1, requestCaptor.getValue().getNewDetail().size());
    }

    @Test
    @WithMockUser
    void createNews_emptyDetail_badRequest() throws Exception {
        // Bài viết phải có ít nhất 1 đoạn nội dung
        CreateNewsRequest request = createNewsRequest();
        request.setNewDetail(List.of());

        mockMvc.perform(MockMvcRequestBuilders.multipart("/news")
                        .file(imagePart())
                        .file(informationPart(request)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.NEWS_DETAIL_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(newsService);
    }

    @Test
    @WithMockUser
    void createNews_withoutImage_badRequest() throws Exception {
        // img không bắt buộc ở controller -> service nhận null và tự chặn
        Mockito.doThrow(new AppException(ErrorCode.NEWS_IMAGE_EMPTY))
                .when(newsService).createNews(ArgumentMatchers.isNull(), ArgumentMatchers.any(CreateNewsRequest.class));

        mockMvc.perform(MockMvcRequestBuilders.multipart("/news")
                        .file(informationPart(createNewsRequest())))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.NEWS_IMAGE_EMPTY.getMessage()));
    }

    @Test
    @WithMockUser
    void createNews_jsonBody_unsupportedMediaType() throws Exception {
        // API chỉ nhận multipart/form-data
        mockMvc.perform(MockMvcRequestBuilders.post("/news")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(createNewsRequest())))
                .andExpect(MockMvcResultMatchers.status().isUnsupportedMediaType())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1008));
        Mockito.verifyNoInteractions(newsService);
    }

    @Test
    void createNews_withoutLogin_unauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.multipart("/news")
                        .file(imagePart())
                        .file(informationPart(createNewsRequest())))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(newsService);
    }

    // ===================== PUT /news (multipart) =====================

    @Test
    @WithMockUser
    void updateNews_withoutImage_success() throws Exception {
        // Không gửi ảnh mới -> giữ ảnh cũ, service nhận img = null
        UUID id = UUID.randomUUID();
        UpdateNewsRequest request = UpdateNewsRequest.builder()
                .publicNewsId(id)
                .title("Lịch thi JLPT tháng 12 (cập nhật)")
                .build();

        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/news")
                        .file(informationPart(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã update news thành công"));

        ArgumentCaptor<UpdateNewsRequest> captor = ArgumentCaptor.forClass(UpdateNewsRequest.class);
        Mockito.verify(newsService).updateNews(ArgumentMatchers.isNull(), captor.capture());
        Assertions.assertEquals(id, captor.getValue().getPublicNewsId());
        Assertions.assertEquals("Lịch thi JLPT tháng 12 (cập nhật)", captor.getValue().getTitle());
    }

    // ===================== DELETE /news/{publicNewsId} =====================

    @Test
    @WithMockUser
    void deleteNews_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/news/{publicNewsId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã xóa news thành công"));
        Mockito.verify(newsService).deleteNews(id);
    }

    @Test
    @WithMockUser
    void deleteNews_newsNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.NEWS_NOT_FOUND)).when(newsService).deleteNews(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/news/{publicNewsId}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.NEWS_NOT_FOUND.getMessage()));
    }

    // ===================== PUT /news-comment =====================

    @Test
    @WithMockUser
    void createComment_formParams_success() throws Exception {
        // Request không có @RequestBody -> dữ liệu được bind từ query/form param
        UUID newsId = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.put("/news-comment")
                        .param("publicNewsId", newsId.toString())
                        .param("comment", "Bài viết rất hữu ích"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Đã comment thành công"));

        ArgumentCaptor<CreateNewsCommentRequest> captor = ArgumentCaptor.forClass(CreateNewsCommentRequest.class);
        Mockito.verify(newsService).createComment(captor.capture());
        Assertions.assertEquals(newsId, captor.getValue().getPublicNewsId());
        Assertions.assertEquals("Bài viết rất hữu ích", captor.getValue().getComment());
    }
}
