package com.example.exam_system.features.course.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.course.dto.request.CreateCourseBatches;
import com.example.exam_system.features.course.dto.request.CreateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.dto.request.CreateCourseSyllabusRequest;
import com.example.exam_system.features.course.dto.request.CreateSyllabusRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseSyllabusRequest;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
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
    @PreAuthorize("hasAuthority('COURSE_CREATE')")
    public void createCourse(MultipartFile courseImg, CreateCourseRequest request) {
        if (courseImg.isEmpty()) {
            throw new AppException(ErrorCode.COURSES_IMAGE_EMPTY);
        }
        // Kiểm tra giảng viên trước để không upload ảnh thừa
        Instructor instructor = userService.existingInstructor(request.getPublicInstructorId());
        String imgURL = cloudinaryFunction.uploadImage(courseImg);
        try {
            Course course = courseMapping.toCourse(request);
            course.setInstructor(instructor);
            course.setImg(imgURL);
            courseRepository.save(course);

            // BUG Insert 6 lần do set cascade nên khi chạy courseRepository.save(course);
            // save luôn syllabus null
            if (request.getSyllabus() != null) {
                List<CourseSyllabus> syllabus = new ArrayList<>();
                for (CreateSyllabusRequest rq : request.getSyllabus()) {
                    CourseSyllabus mapping = syllabusMapping.toCourseSyllabus(rq);
                    mapping.setCourse(course);
                    syllabus.add(mapping);
                }
                syllabusRepository.saveAll(syllabus);
            }

            if (request.getBatches() != null) {
                List<CourseBatches> batches = new ArrayList<>();
                for (CreateCourseBatches batch : request.getBatches()) {
                    CourseBatches mapping = batchesMapping.toCourseBatches(batch);
                    mapping.setCourse(course);
                    batches.add(mapping);
                }
                batchesRepository.saveAll(batches);
            }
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

    // ADMIN: cập nhật thông tin khóa học, không động đến batches và syllabus
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_UPDATE')")
    public CourseDetailResponse updateCourse(UUID publicCourseId, MultipartFile img, UpdateCourseRequest request) {
        Course course = existingCourse(publicCourseId);
        if (courseRepository.existsByTitleAndPublicIdNot(request.getTitle(), publicCourseId)) {
            throw new AppException(ErrorCode.COURSES_TITLE_DUPLICATED);
        }
        Instructor instructor = userService.existingInstructor(request.getPublicInstructorId());

        courseMapping.updateCourse(course, request);
        course.setInstructor(instructor);
        // Không gửi ảnh thì giữ ảnh cũ, upload sau cùng để không tải ảnh thừa
        if (img != null && !img.isEmpty()) {
            course.setImg(cloudinaryFunction.uploadImage(img));
        }
        courseRepository.save(course);
        return getCourseDetail(publicCourseId);
    }

    // ADMIN: xóa mềm khóa học, chỉ chuyển active về false và giữ nguyên dữ liệu liên quan
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_DELETE')")
    public void deleteCourse(UUID publicCourseId) {
        Course course = existingCourse(publicCourseId);
        course.setActive(false);
        courseRepository.save(course);
    }

    // ADMIN: lấy danh sách lớp khai giảng của khóa học
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CourseBatchesResponse> getBatches(UUID publicCourseId) {
        Course course = existingCourse(publicCourseId);
        return batchesRepository.findBatchesByCourseId(course.getId());
    }

    // ADMIN: thêm lớp khai giảng cho khóa học
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_CREATE')")
    public CourseBatchesResponse createBatches(CreateCourseBatchesRequest request) {
        checkBatchesSize(request.getMaxSize(), request.getCurrentSize());
        Course course = existingCourse(request.getPublicCourseId());
        CourseBatches batches = batchesMapping.toCourseBatches(request);
        batches.setCourse(course);
        batchesRepository.save(batches);
        return toBatchesResponse(batches);
    }

    // ADMIN: cập nhật lớp khai giảng
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_UPDATE')")
    public CourseBatchesResponse updateBatches(UUID publicBatchesId, UpdateCourseBatchesRequest request) {
        checkBatchesSize(request.getMaxSize(), request.getCurrentSize());
        CourseBatches batches = existingBatches(publicBatchesId);
        batchesMapping.updateCourseBatches(batches, request);
        batchesRepository.save(batches);
        return toBatchesResponse(batches);
    }

    // ADMIN: xóa lớp khai giảng
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_DELETE')")
    public void deleteBatches(UUID publicBatchesId) {
        CourseBatches batches = existingBatches(publicBatchesId);
        batchesRepository.delete(batches);
    }

    // ADMIN: thêm chặng lộ trình cho khóa học
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_CREATE')")
    public SyllabusResponse createSyllabus(CreateCourseSyllabusRequest request) {
        Course course = existingCourse(request.getPublicCourseId());
        CourseSyllabus syllabus = syllabusMapping.toCourseSyllabus(request);
        syllabus.setCourse(course);
        syllabusRepository.save(syllabus);
        return toSyllabusResponse(syllabus);
    }

    // ADMIN: cập nhật chặng lộ trình
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_UPDATE')")
    public SyllabusResponse updateSyllabus(UUID publicSyllabusId, UpdateCourseSyllabusRequest request) {
        CourseSyllabus syllabus = existingSyllabus(publicSyllabusId);
        syllabusMapping.updateCourseSyllabus(syllabus, request);
        syllabusRepository.save(syllabus);
        return toSyllabusResponse(syllabus);
    }

    // ADMIN: xóa chặng lộ trình
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('COURSE_DELETE')")
    public void deleteSyllabus(UUID publicSyllabusId) {
        CourseSyllabus syllabus = existingSyllabus(publicSyllabusId);
        syllabusRepository.delete(syllabus);
    }

    private Course existingCourse(UUID publicCourseId) {
        return courseRepository.findByPublicIdAndActiveTrue(publicCourseId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSES_NOT_FOUND));
    }

    private CourseBatches existingBatches(UUID publicBatchesId) {
        return batchesRepository.findByPublicIdAndCourseActiveTrue(publicBatchesId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSES_BATCHES_NOT_FOUND));
    }

    private CourseSyllabus existingSyllabus(UUID publicSyllabusId) {
        return syllabusRepository.findByPublicIdAndCourseActiveTrue(publicSyllabusId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSES_SYLLABUS_NOT_FOUND));
    }

    // Sĩ số hiện tại không được vượt quá sĩ số tối đa
    private void checkBatchesSize(Long maxSize, Long currentSize) {
        if (currentSize > maxSize) {
            throw new AppException(ErrorCode.COURSES_BATCHES_SIZE_INVALID);
        }
    }

    private CourseBatchesResponse toBatchesResponse(CourseBatches batches) {
        return new CourseBatchesResponse(batches.getPublicId(), batches.getTitle(), batches.getStart(),
                batches.getSchedule(), batches.getMaxSize(), batches.getCurrentSize());
    }

    private SyllabusResponse toSyllabusResponse(CourseSyllabus syllabus) {
        return SyllabusResponse.builder()
                .publicSyllabusId(syllabus.getPublicId())
                .stageLabel(syllabus.getStageLabel())
                .syllabusTitle(syllabus.getTitle())
                .content(syllabus.getContent())
                .build();
    }

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Lớp đang mở (khóa học chưa xóa mềm, lớp còn chỗ), kèm course và instructor
    @PreAuthorize("hasRole('ADMIN')")
    public List<CourseBatches> getOpenBatches(int limit) {
        return batchesRepository.findOpenBatches(PageRequest.of(0, limit));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public long countOpenBatches() {
        return batchesRepository.countOpenBatches();
    }
}
