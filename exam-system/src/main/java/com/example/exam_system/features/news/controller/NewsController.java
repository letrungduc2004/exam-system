package com.example.exam_system.features.news.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.news.dto.request.CreateNewsCommentRequest;
import com.example.exam_system.features.news.dto.request.CreateNewsRequest;
import com.example.exam_system.features.news.dto.request.UpdateNewsRequest;
import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsResponse;
import com.example.exam_system.features.news.service.NewsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
//import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@Slf4j
public class NewsController {
    private final NewsService newsService;

    @GetMapping("/news")
    public APIResponse<Page<NewsResponse>> getNews(@RequestParam(required = false) String type,
                                                   Pageable pageable) {
        APIResponse<Page<NewsResponse>> response = APIResponse.<Page<NewsResponse>>builder()
                .code(1000)
                .message("Danh sách các news")
                .data(newsService.getNews(type, pageable))
                .build();
        return response;
    }

    @GetMapping("/news-detail/{newsId}")
    public APIResponse<NewsDetailResponse> getNewsDetail(@PathVariable(name = "newsId") Long newsId) {
        APIResponse<NewsDetailResponse> response = APIResponse.<NewsDetailResponse>builder()
                .code(1000)
                .message("Chi tiết bài tin")
                .data(newsService.getNewsDetail(newsId))
                .build();
        return response;
    }


    @PostMapping("/news")
    public APIResponse<Void> createNews(@RequestBody CreateNewsRequest request) {
        newsService.createNews(request);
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

    @DeleteMapping("/news/{newsId}")
    public APIResponse<Void> deleteNews(@PathVariable(name = "newsId") Long id) {
        newsService.deleteNews(id);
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
