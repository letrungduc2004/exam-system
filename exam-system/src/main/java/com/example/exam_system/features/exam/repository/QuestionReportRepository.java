package com.example.exam_system.features.exam.repository;

import com.example.exam_system.features.exam.entity.QuestionReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionReportRepository extends JpaRepository<QuestionReport, Long> {
}
