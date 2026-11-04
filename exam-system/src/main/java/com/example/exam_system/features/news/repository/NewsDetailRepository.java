package com.example.exam_system.features.news.repository;

import com.example.exam_system.features.news.dto.response.NewsDetailFieldResponse;
import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsInformationDetailResponse;
import com.example.exam_system.features.news.entity.NewsDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NewsDetailRepository extends JpaRepository<NewsDetail, Long> {
    @Query("select new com.example.exam_system.features.news.dto.response.NewsDetailFieldResponse(" +
            "n.header, n.content ) " +
            "from NewsDetail n " +
            "where n.news.id = :id")
    List<NewsDetailFieldResponse> getNewsDetailById(@Param("id") Long id);

    @Query("select new com.example.exam_system.features.news.dto.response.NewsInformationDetailResponse(" +
            "n.id, n.header, n.content ) " +
            "from NewsDetail n " +
            "where n.news.id = :newsId " +
            "order by n.id asc")
    List<NewsInformationDetailResponse> getNewsInformationDetail(@Param("newsId") Long newsId);
}
