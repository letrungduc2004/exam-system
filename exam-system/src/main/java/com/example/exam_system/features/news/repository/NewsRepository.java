package com.example.exam_system.features.news.repository;

import com.example.exam_system.features.news.dto.response.NewsDetailResponse;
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

    @Query("select new com.example.exam_system.features.news.dto.response.NewsResponse(n.publicId , n.category, n.title, n.subTitle, " +
            "n. date, n.readTime, n.image, n.views, n.isHero, n.isTrending, n.isPopular, ins.fullName, ins.avatar) " +
            "from  News n " +
            "join n.instructor ins " +
            "where (:type is null or n.category =:type) ")

    Page<NewsResponse> getNews(String type, Pageable pageable);
    @Query("select new com.example.exam_system.features.news.dto.response.NewsDetailResponse(" +
            "n.id, n.publicId, n.category, n.title, n.subTitle, n.date, n.readTime, n.image, n.views, n.instructor.id ) " +
            "from News n " +
            "where n.publicId = :publicNewsId")
    Optional<NewsDetailResponse> getNewsById(@Param("publicNewsId") UUID publicNewsId);

    @Query("select new com.example.exam_system.features.news.dto.response.NewsRelatedDetailResponse(" +
            "n.publicId, n.title, n.date, n.image) " +
            "from News n " +
            "where n.id <> :newsId and (:category is null or n.category = :category)")
    List<NewsRelatedDetailResponse> getRelatedNews(@Param("newsId") Long newsId, @Param("category") String category, Pageable pageable);

    Optional<News> findByPublicId(UUID publicId);
}
