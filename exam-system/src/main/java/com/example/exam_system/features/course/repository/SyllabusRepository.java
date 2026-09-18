package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseSyllabusRepository extends JpaRepository<CourseSyllabus, Long> {
}
