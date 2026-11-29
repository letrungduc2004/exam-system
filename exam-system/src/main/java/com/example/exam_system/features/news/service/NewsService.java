package com.example.exam_system.features.news.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.dto.response.InstructorFieldResponse;
import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.news.dto.request.*;
import com.example.exam_system.features.news.dto.response.*;
import com.example.exam_system.features.news.entity.News;
import com.example.exam_system.features.news.entity.NewsComment;
import com.example.exam_system.features.news.entity.NewsDetail;
import com.example.exam_system.features.news.mapper.NewsMapping;
import com.example.exam_system.features.news.repository.NewsCommentRepository;
import com.example.exam_system.features.news.repository.NewsDetailRepository;
import com.example.exam_system.features.news.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NewsService {
    private final NewsDetailRepository newsDetailRepository;
    private final NewsCommentRepository newsCommentRepository;
    private final NewsRepository newsRepository;
    private final CloudinaryFunction cloudinaryFunction;
    private final NewsMapping newsMapping;
    private final UserService userService;

    public Page<NewsResponse> getNews(String type, String title, Pageable pageable) {
        Page<NewsResponse> news = newsRepository.getNews(type, title, pageable);
        return new PageImpl<>(news.getContent(), news.getPageable(), news.getTotalElements());
    }

    public NewsDetailResponse getNewsDetail(UUID publicNewsId) {
        NewsDetailResponse response = newsRepository.getNewsById(publicNewsId)
                .orElseThrow(() -> new AppException(ErrorCode.NEWS_NOT_FOUND));
        Long newsId = response.getId();

        // Instructor + Detail + Related News + Comment
        InstructorFieldResponse instructor = userService.findInstructorFieldById(response.getInstructorId());
        List<NewsDetailFieldResponse> detail = newsDetailRepository.getNewsDetailById(newsId);
        List<NewsRelatedDetailResponse> related = newsRepository.getRelatedNews(
                newsId, response.getCategory(), PageRequest.of(0, 4)
        );

        List<NewsCommentDetailResponse> comments = newsCommentRepository.getCommentsByNewsId(newsId);
        response.setInstructorResponse(instructor);
        response.setDetail(detail);
        response.setRelated(related);
        response.setComment(comments);
        return response;
    }

    public NewsInformationResponse getNewsInformation(UUID publicNewsId) {
        NewsInformationResponse response = newsRepository.getNewsInformation(publicNewsId)
                .orElseThrow(() -> new AppException(ErrorCode.NEWS_NOT_FOUND));

        List<NewsInformationDetailResponse> detail = newsDetailRepository.getNewsInformationDetail(response.getId());
        response.setDetail(detail);
        return response;
    }


    @Transactional(rollbackFor = Exception.class)
    public void createNews(MultipartFile img, CreateNewsRequest request) {
        if (img == null || img.isEmpty()) {
            throw new AppException(ErrorCode.NEWS_IMAGE_EMPTY);
        }
        News news = newsMapping.toNews(request);

        Instructor instructor = userService.existingInstructor(request.getPublicInstructorId());

        // Upload ảnh sau khi đã kiểm tra instructor để tránh upload ảnh thừa
        String imgUpload = cloudinaryFunction.uploadImage(img);
        news.setImage(imgUpload);
        news.setInstructor(instructor);

        //List<NewsDetail> newsDetail = new ArrayList<>();
        for (CreateNewsDetailRequest rq : request.getNewDetail()) {
            NewsDetail detail = newsMapping.toNewsDetail(rq);
            // Set quan hệ 2 chiều để update bằng cascade
            news.addNewsAndNewsDetail(detail);
        }
        newsRepository.save(news);
    }


    @Transactional(rollbackFor = Exception.class)
    public void updateNews(MultipartFile img, UpdateNewsRequest request) {
        News news = newsRepository.findByPublicId(request.getPublicNewsId())
                .orElseThrow(() -> new AppException(ErrorCode.NEWS_NOT_FOUND));

        if (img != null && !img.isEmpty()) {
            String imgUpload = cloudinaryFunction.uploadImage(img);
            news.setImage(imgUpload);
        }
        newsMapping.mappingNews(news, request);
        Instructor instructor = userService.existingInstructor(request.getPublicInstructorId());
        news.setInstructor(instructor);

        // Update NewsDetail
        // Xoá tất cả detail bài thi cũ => tạo mới lại
        news.getDetail().clear();
        for (UpdateNewsDetailRequest detail : request.getNewDetail()) {
            NewsDetail mapping = newsMapping.toNewsDetailCreate(detail);
            // Set quan hệ 2 chiều
            news.addNewsAndNewsDetail(mapping);
        }
        newsRepository.save(news);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(UUID publicNewsId) {
        News news = newsRepository.findByPublicId(publicNewsId)
                .orElseThrow(() -> new AppException(ErrorCode.NEWS_NOT_FOUND));

        newsRepository.delete(news);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createComment(CreateNewsCommentRequest request) {
        User user = userService.existingUser(request.getUserId());
        News news = newsRepository.findByPublicId(request.getPublicNewsId())
                .orElseThrow(() -> new AppException(ErrorCode.NEWS_NOT_FOUND));
        NewsComment comment = NewsComment.builder()
                .comment(request.getComment())
                .date(new Date())
                .user(user)
                .news(news)
                .build();
        newsCommentRepository.save(comment);
    }

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Bình luận tin tức gần nhất (đã kèm user và news)
    @PreAuthorize("hasRole('ADMIN')")
    public List<NewsComment> getLatestComments(int limit) {
        return newsCommentRepository.findLatestComments(PageRequest.of(0, limit));
    }
}
