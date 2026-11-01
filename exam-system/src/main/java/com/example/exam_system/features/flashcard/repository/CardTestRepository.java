package com.example.exam_system.features.flashcard.repository;

import com.example.exam_system.features.flashcard.entity.CardTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardTestRepository extends JpaRepository<CardTest, Long> {
}
