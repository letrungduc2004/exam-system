package com.example.exam_system.features.course.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.dto.request.CreateSaleFieldCourseRequest;
import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.CourseBatches;
import com.example.exam_system.features.course.entity.SaleCourses;
import com.example.exam_system.features.course.mapper.SaleCourseMapping;
import com.example.exam_system.features.course.repository.BatchesRepository;
import com.example.exam_system.features.course.repository.CourseRepository;
import com.example.exam_system.features.course.repository.SaleCourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SaleCourseService {
    private final SaleCourseRepository saleCourseRepository;
    private final CourseRepository courseRepository;
    private final BatchesRepository batchesRepository;
    private final SaleCourseMapping saleCourseMapping;

    @Transactional(rollbackFor = Exception.class)
    public void saleCourseBatches(CreateSaleCourseRequest request) {
        try {
            SaleCourses mapping = saleCourseMapping.toSaleCourses(request);

            Course course = courseRepository.findByPublicId(request.getPublicCourseId()).orElseThrow(()
                    -> new AppException(ErrorCode.COURSES_NOT_FOUND));
            mapping.setCourse(course);
            saleCourseRepository.save(mapping);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.COURSES_SALES_DUPLICATED);
        }
    }


//    @Transactional(rollbackFor = Exception.class)
//    public void saleCourse(CreateSaleFieldCourseRequest request) {
//        try {
//            SaleCourses mapping = saleCourseMapping.toSaleCourses(request);
//
//            CourseBatches batches = batchesRepository.findById(request.getIdBatches()).orElseThrow(()
//                    -> new AppException(ErrorCode.COURSES_BATCHES_NOT_FOUND));
//            mapping.setBatches(batches);
//            saleCourseRepository.save(mapping);
//        } catch (DataIntegrityViolationException e) {
//            throw new AppException(ErrorCode.COURSES_SALES_DUPLICATED);
//        }
//    }
}
