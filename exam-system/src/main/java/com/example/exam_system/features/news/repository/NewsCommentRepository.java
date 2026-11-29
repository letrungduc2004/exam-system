package com.example.exam_system.features.news.repository;

import com.example.exam_system.features.news.dto.response.NewsCommentDetailResponse;
import com.example.exam_system.features.news.entity.NewsComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsCommentRepository extends JpaRepository<NewsComment, Long> {

    @Query("select new com.example.exam_system.features.news.dto.response.NewsCommentDetailResponse(" +
            "u.fullName, c.comment, c.date) " +
            "from NewsComment c " +
            "left join c.user u " +
            "where c.news.id = :newsId " +
            "order by c.date desc")
    List<NewsCommentDetailResponse> getCommentsByNewsId(@Param("newsId") Long newsId);

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Bình luận tin tức gần nhất
    @Query("select c from NewsComment c " +
            "join fetch c.user u " +
            "join fetch c.news n " +
            "order by c.date desc, c.id desc")
    List<NewsComment> findLatestComments(Pageable pageable);
}
