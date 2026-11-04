package com.example.exam_system.features.news.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.news.dto.request.CreateNewsCommentRequest;
import com.example.exam_system.features.news.dto.request.CreateNewsRequest;
import com.example.exam_system.features.news.dto.request.UpdateNewsRequest;
import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsInformationResponse;
import com.example.exam_system.features.news.dto.response.NewsResponse;
import com.example.exam_system.features.news.service.NewsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
//import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class NewsController {
    private final NewsService newsService;

    @GetMapping("/news")
    public APIResponse<Page<NewsResponse>> getNews(@RequestParam(required = false) String type,
                                                   @RequestParam(required = false) String title,
                                                   Pageable pageable) {
        APIResponse<Page<NewsResponse>> response = APIResponse.<Page<NewsResponse>>builder()
                .code(1000)
                .message("Danh sách các news")
                .data(newsService.getNews(type,title, pageable))
                .build();
        return response;
    }

    @GetMapping("/news-detail/{publicNewsId}")
    public APIResponse<NewsDetailResponse> getNewsDetail(@PathVariable(name = "publicNewsId") UUID publicNewsId) {
        APIResponse<NewsDetailResponse> response = APIResponse.<NewsDetailResponse>builder()
                .code(1000)
                .message("Chi tiết bài tin")
                .data(newsService.getNewsDetail(publicNewsId))
                .build();
        return response;
    }

    @GetMapping("/news/{publicNewsId}")
    public APIResponse<NewsInformationResponse> getNewsInformation(@PathVariable(name = "publicNewsId") UUID publicNewsId) {
        APIResponse<NewsInformationResponse> response = APIResponse.<NewsInformationResponse>builder()
                .code(1000)
                .message("Thông tin chi tiết news")
                .data(newsService.getNewsInformation(publicNewsId))
                .build();
        return response;
    }


    @PostMapping(value = "/news", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public APIResponse<Void> createNews(
            @RequestPart(name = "img", required = false) MultipartFile img,
            @RequestPart(name = "information") @Valid CreateNewsRequest request) {
        newsService.createNews(img, request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã tạo news thành công")
                .build();
        return response;
    }

    @PutMapping("/news")
    public APIResponse<Void> updateNews(
            @RequestPart(name = "img", required = false) MultipartFile img,
            @RequestPart(name = "information") UpdateNewsRequest request) {
        newsService.updateNews(img, request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã update news thành công")
                .build();
        return response;
    }

    @DeleteMapping("/news/{publicNewsId}")
    public APIResponse<Void> deleteNews(@PathVariable(name = "publicNewsId") UUID publicNewsId) {
        newsService.deleteNews(publicNewsId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa news thành công")
                .build();
        return response;
    }


    @PutMapping("/news-comment")
    public APIResponse<Void> createComment(CreateNewsCommentRequest request) {
        newsService.createComment(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã comment thành công")
                .build();
        return response;
    }
}
