package com.example.exam_system.features.learning.repository;

import com.example.exam_system.features.learning.entity.Grammar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GrammarRepository extends JpaRepository<Grammar, Long> {
    List<Grammar> findByLevel(String level);

    Optional<Grammar> findByPublicId(UUID publicId);
}
