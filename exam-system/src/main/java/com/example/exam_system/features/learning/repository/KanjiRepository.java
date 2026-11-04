package com.example.exam_system.features.learning.repository;

import com.example.exam_system.features.learning.entity.Kanji;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KanjiRepository extends JpaRepository<Kanji, Long> {
    List<Kanji> findByLevel(String level);

    Optional<Kanji> findByPublicId(UUID publicId);
}
