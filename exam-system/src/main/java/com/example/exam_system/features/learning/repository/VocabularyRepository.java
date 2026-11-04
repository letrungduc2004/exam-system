package com.example.exam_system.features.learning.repository;

import com.example.exam_system.features.learning.entity.Vocabulary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {
    List<Vocabulary> findByLevel(String level);

    Optional<Vocabulary> findByPublicId(UUID publicId);
}
