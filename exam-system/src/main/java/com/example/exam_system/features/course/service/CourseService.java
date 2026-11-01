package com.example.exam_system.features.course.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.course.dto.request.CreateCourseBatches;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.dto.request.CreateSyllabusRequest;
import com.example.exam_system.features.course.dto.response.*;
import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.CourseBatches;
import com.example.exam_system.features.course.entity.CourseSyllabus;
import com.example.exam_system.features.course.mapper.BatchesMapping;
import com.example.exam_system.features.course.mapper.CourseMapping;
import com.example.exam_system.features.course.mapper.SyllabusMapping;
import com.example.exam_system.features.course.repository.BatchesRepository;
import com.example.exam_system.features.course.repository.CourseCommentRepository;
import com.example.exam_system.features.course.repository.CourseRepository;
import com.example.exam_system.features.course.repository.SyllabusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {
    private final SyllabusRepository syllabusRepository;
    private final CourseRepository courseRepository;
    private final BatchesRepository batchesRepository;
    private final CourseCommentRepository commentRepository;
    private final CloudinaryFunction cloudinaryFunction;
    private final UserService userService;
    private final CourseMapping courseMapping;
    private final SyllabusMapping syllabusMapping;
    private final BatchesMapping batchesMapping;


    public List<CourseResponse> getCourse(String title, String type) {
        if (title != null && title.isEmpty()) {
            title = null;
        }
        if (type != null && type.isEmpty()) {
            type = null;
        }
        List<CourseResponse> course = courseRepository.findByTitleAndType(title, type);
        return course;
    }

    public  List<CourseFieldResponse> getFieldCourse(String type) {
        if (type != null && type.isEmpty()) {
            type = null;
        }
        List<CourseFieldResponse> course = courseRepository.getFieldCourse( type);
        return course;
    }

    @Transactional(rollbackFor = Exception.class)
    public void createCourse(MultipartFile courseImg, CreateCourseRequest request) {
        String imgURL = cloudinaryFunction.uploadImage(courseImg);
        try {
            Course course = courseMapping.toCourse(request);
            Instructor instructor = userService.existingInstructor(request.getPublicInstructorId());
            course.setInstructor(instructor);
            course.setImg(imgURL);
            courseRepository.save(course);

            // BUG Insert 6 lần do set cascade nên khi chạy courseRepository.save(course);
            // save luôn syllabus null
            List<CourseSyllabus> syllabus = new ArrayList<>();
            for (CreateSyllabusRequest rq : request.getSyllabus()) {
                CourseSyllabus mapping = syllabusMapping.toCourseSyllabus(rq);
                mapping.setCourse(course);
                syllabus.add(mapping);
            }
            syllabusRepository.saveAll(syllabus);

            List<CourseBatches> batches = new ArrayList<>();
            for (CreateCourseBatches batch : request.getBatches()) {
                CourseBatches mapping = batchesMapping.toCourseBatches(batch);
                mapping.setCourse(course);
                batches.add(mapping);
            }
            batchesRepository.saveAll(batches);
        } catch (Exception e) {
            log.error("Lỗi " + e.getMessage());
            throw e;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public CourseDetailResponse getCourseDetail(UUID publicCourseId) {
        CourseDetailResponse course =  courseRepository.findCourseDetail(publicCourseId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSES_NOT_FOUND));
        Long courseId = course.getId();

        List<SyllabusResponse> syllabus = syllabusRepository.findSyllabusByCourseId(courseId);
        List<CommentResponse> comment = commentRepository.findCommentByCourseId(courseId);
        List<CourseBatchesResponse> batches = batchesRepository.findBatchesByCourseId(courseId);
        InstructorResponse instructor = userService.findInstructorById(course.getInstructorId());

        course.setCommentResponse(comment);
        course.setSyllabusResponse(syllabus);
        course.setInstructorResponse(instructor);
        course.setBatchesResponses(batches);
        return course;
    }



}
