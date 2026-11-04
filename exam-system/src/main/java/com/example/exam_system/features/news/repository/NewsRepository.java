package com.example.exam_system.features.news.repository;

import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsInformationResponse;
import com.example.exam_system.features.news.dto.response.NewsRelatedDetailResponse;
import com.example.exam_system.features.news.dto.response.NewsResponse;
import com.example.exam_system.features.news.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

    @Query("SELECT new com.example.exam_system.features.news.dto.response.NewsResponse(" +
            "n.publicId, n.category, n.title, n.subTitle, " +
            "n.date, n.readTime, n.image, n.views, " +
            "n.isHero, n.isTrending, n.isPopular, " +
            "ins.fullName, ins.avatar) " +
            "FROM News n " +
            "JOIN n.instructor ins " +
            "WHERE (:title IS NULL OR :title = '' " +
            "OR LOWER(n.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:type IS NULL OR n.category = :type)")
    Page<NewsResponse> getNews(String type, String title, Pageable pageable);

    @Query("select new com.example.exam_system.features.news.dto.response.NewsDetailResponse(" +
            "n.id, n.publicId, n.category, n.title, n.subTitle, n.date, n.readTime, n.image, n.views, n.instructor.id ) " +
            "from News n " +
            "where n.publicId = :publicNewsId")
    Optional<NewsDetailResponse> getNewsById(@Param("publicNewsId") UUID publicNewsId);

    @Query("select new com.example.exam_system.features.news.dto.response.NewsInformationResponse(" +
            "n.id, n.publicId, n.category, n.title, n.subTitle, ins.publicId, ins.fullName, n.readTime, n.image, " +
            "n.isHero, n.isTrending, n.isPopular) " +
            "from News n " +
            "left join n.instructor ins " +
            "where n.publicId = :publicNewsId")
    Optional<NewsInformationResponse> getNewsInformation(@Param("publicNewsId") UUID publicNewsId);

    @Query("select new com.example.exam_system.features.news.dto.response.NewsRelatedDetailResponse(" +
            "n.publicId, n.title, n.date, n.image) " +
            "from News n " +
            "where n.id <> :newsId and (:category is null or n.category = :category)")
    List<NewsRelatedDetailResponse> getRelatedNews(@Param("newsId") Long newsId, @Param("category") String category, Pageable pageable);

    Optional<News> findByPublicId(UUID publicId);
}
