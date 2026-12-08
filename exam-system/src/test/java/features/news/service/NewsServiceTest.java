package features.news.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.response.InstructorFieldResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.news.dto.request.*;
import com.example.exam_system.features.news.dto.response.NewsDetailFieldResponse;
import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
import com.example.exam_system.features.news.entity.News;
import com.example.exam_system.features.news.entity.NewsComment;
import com.example.exam_system.features.news.entity.NewsDetail;
import com.example.exam_system.features.news.mapper.NewsMapping;
import com.example.exam_system.features.news.repository.NewsCommentRepository;
import com.example.exam_system.features.news.repository.NewsDetailRepository;
import com.example.exam_system.features.news.repository.NewsRepository;
import com.example.exam_system.features.news.service.NewsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NewsServiceTest {

    @Mock NewsDetailRepository newsDetailRepository;
    @Mock NewsCommentRepository newsCommentRepository;
    @Mock NewsRepository newsRepository;
    @Mock CloudinaryFunction cloudinaryFunction;
    @Mock NewsMapping newsMapping;
    @Mock UserService userService;

    @InjectMocks NewsService newsService;

    private final UUID newsId = UUID.randomUUID();
    private final UUID instructorId = UUID.randomUUID();
    private final MultipartFile img = new MockMultipartFile("img", "a.png", "image/png", new byte[]{1, 2});

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    @Nested
    @DisplayName("Chi tiết tin tức")
    class Detail {
        @Test
        @DisplayName("Gộp đủ tác giả, nội dung, tin liên quan (tối đa 4) và bình luận")
        void aggregatesAllParts() {
            NewsDetailResponse response = new NewsDetailResponse(1L, newsId, "meo-thi", "Tiêu đề", null,
                    null, "5 phút", null, 10L, 7L);
            InstructorFieldResponse instructor = new InstructorFieldResponse();
            List<NewsDetailFieldResponse> detail = List.of(new NewsDetailFieldResponse("Mở đầu", "Nội dung"));
            when(newsRepository.getNewsById(newsId)).thenReturn(Optional.of(response));
            when(userService.findInstructorFieldById(7L)).thenReturn(instructor);
            when(newsDetailRepository.getNewsDetailById(1L)).thenReturn(detail);
            when(newsRepository.getRelatedNews(1L, "meo-thi", PageRequest.of(0, 4))).thenReturn(List.of());
            when(newsCommentRepository.getCommentsByNewsId(1L)).thenReturn(List.of());

            NewsDetailResponse result = newsService.getNewsDetail(newsId);

            assertThat(result.getInstructorResponse()).isSameAs(instructor);
            assertThat(result.getDetail()).isSameAs(detail);
            assertThat(result.getRelated()).isEmpty();
            assertThat(result.getComment()).isEmpty();
        }

        @Test
        @DisplayName("Tin tức không tồn tại -> NEWS_NOT_FOUND")
        void notFound() {
            when(newsRepository.getNewsById(newsId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> newsService.getNewsDetail(newsId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.NEWS_NOT_FOUND));
            verifyNoInteractions(userService, newsDetailRepository, newsCommentRepository);
        }
    }

    @Nested
    @DisplayName("Tạo tin tức")
    class Create {
        private final CreateNewsRequest request = CreateNewsRequest.builder()
                .title("Tiêu đề").publicInstructorId(instructorId)
                .newDetail(List.of(new CreateNewsDetailRequest(), new CreateNewsDetailRequest()))
                .build();

        @Test
        @DisplayName("Không có ảnh -> NEWS_IMAGE_EMPTY, không upload và không lưu")
        void emptyImage() {
            MultipartFile empty = new MockMultipartFile("img", new byte[0]);

            assertThatThrownBy(() -> newsService.createNews(empty, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.NEWS_IMAGE_EMPTY));
            assertThatThrownBy(() -> newsService.createNews(null, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.NEWS_IMAGE_EMPTY));
            verifyNoInteractions(cloudinaryFunction, newsRepository);
        }

        @Test
        @DisplayName("Giảng viên không tồn tại -> không upload ảnh thừa")
        void instructorNotFound_noUpload() {
            when(newsMapping.toNews(request)).thenReturn(new News());
            when(userService.existingInstructor(instructorId))
                    .thenThrow(new AppException(ErrorCode.INSTRUCTOR_NOT_FOUND));

            assertThatThrownBy(() -> newsService.createNews(img, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.INSTRUCTOR_NOT_FOUND));
            verifyNoInteractions(cloudinaryFunction);
            verify(newsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Thành công: gắn ảnh, giảng viên và nội dung chi tiết 2 chiều rồi lưu")
        void success() {
            News news = new News();
            Instructor instructor = new Instructor();
            when(newsMapping.toNews(request)).thenReturn(news);
            when(userService.existingInstructor(instructorId)).thenReturn(instructor);
            when(cloudinaryFunction.uploadImage(img)).thenReturn("https://img/a.png");
            when(newsMapping.toNewsDetail(any())).thenAnswer(inv -> new NewsDetail());

            newsService.createNews(img, request);

            assertThat(news.getImage()).isEqualTo("https://img/a.png");
            assertThat(news.getInstructor()).isSameAs(instructor);
            assertThat(news.getDetail()).hasSize(2)
                    .allSatisfy(d -> assertThat(d.getNews()).isSameAs(news));
            verify(newsRepository).save(news);
        }
    }

    @Nested
    @DisplayName("Cập nhật tin tức")
    class Update {
        private UpdateNewsRequest request() {
            return UpdateNewsRequest.builder().publicNewsId(newsId).publicInstructorId(instructorId)
                    .newDetail(List.of(new UpdateNewsDetailRequest())).build();
        }

        @Test
        @DisplayName("Không gửi ảnh mới -> giữ ảnh cũ; nội dung chi tiết cũ bị thay bằng mới")
        void keepOldImage_replaceDetail() {
            News news = new News();
            news.setImage("old.png");
            news.addNewsAndNewsDetail(new NewsDetail());
            NewsDetail fresh = new NewsDetail();
            when(newsRepository.findByPublicId(newsId)).thenReturn(Optional.of(news));
            when(userService.existingInstructor(instructorId)).thenReturn(new Instructor());
            when(newsMapping.toNewsDetailCreate(any())).thenReturn(fresh);

            newsService.updateNews(null, request());

            assertThat(news.getImage()).isEqualTo("old.png");
            assertThat(news.getDetail()).containsExactly(fresh);
            verifyNoInteractions(cloudinaryFunction);
            verify(newsRepository).save(news);
        }

        @Test
        @DisplayName("Có ảnh mới -> upload và thay ảnh")
        void newImage_uploaded() {
            News news = new News();
            news.setImage("old.png");
            when(newsRepository.findByPublicId(newsId)).thenReturn(Optional.of(news));
            when(cloudinaryFunction.uploadImage(img)).thenReturn("new.png");
            when(userService.existingInstructor(instructorId)).thenReturn(new Instructor());
            when(newsMapping.toNewsDetailCreate(any())).thenReturn(new NewsDetail());

            newsService.updateNews(img, request());

            assertThat(news.getImage()).isEqualTo("new.png");
        }

        @Test
        @DisplayName("Tin tức không tồn tại -> NEWS_NOT_FOUND")
        void notFound() {
            when(newsRepository.findByPublicId(newsId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> newsService.updateNews(img, request()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.NEWS_NOT_FOUND));
            verifyNoInteractions(cloudinaryFunction);
        }
    }

    @Nested
    @DisplayName("Bình luận")
    class Comment {
        @Test
        @DisplayName("Tạo bình luận: gắn user, tin tức, nội dung và thời gian")
        void create_success() {
            UUID userId = UUID.randomUUID();
            User user = User.builder().id(userId).build();
            News news = new News();
            when(userService.existingUser(userId)).thenReturn(user);
            when(newsRepository.findByPublicId(newsId)).thenReturn(Optional.of(news));

            newsService.createComment(new CreateNewsCommentRequest(userId, newsId, "Hay quá"));

            ArgumentCaptor<NewsComment> captor = ArgumentCaptor.forClass(NewsComment.class);
            verify(newsCommentRepository).save(captor.capture());
            NewsComment saved = captor.getValue();
            assertThat(saved.getComment()).isEqualTo("Hay quá");
            assertThat(saved.getUser()).isSameAs(user);
            assertThat(saved.getNews()).isSameAs(news);
            assertThat(saved.getDate()).isNotNull();
        }

        @Test
        @DisplayName("Bình luận vào tin không tồn tại -> NEWS_NOT_FOUND, không lưu")
        void create_newsNotFound() {
            UUID userId = UUID.randomUUID();
            when(userService.existingUser(userId)).thenReturn(new User());
            when(newsRepository.findByPublicId(newsId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> newsService.createComment(new CreateNewsCommentRequest(userId, newsId, "x")))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.NEWS_NOT_FOUND));
            verify(newsCommentRepository, never()).save(any());
        }
    }
}
