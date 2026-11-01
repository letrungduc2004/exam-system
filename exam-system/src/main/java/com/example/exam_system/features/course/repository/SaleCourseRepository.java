package com.example.exam_system.features.course.repository;

import com.example.exam_system.features.course.entity.SaleCourses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleCourseRepository extends JpaRepository<SaleCourses, Long> {
}
