package features.courses.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.course.dto.request.*;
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
import com.example.exam_system.features.course.service.CourseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock SyllabusRepository syllabusRepository;
    @Mock CourseRepository courseRepository;
    @Mock BatchesRepository batchesRepository;
    @Mock CourseCommentRepository commentRepository;
    @Mock CloudinaryFunction cloudinaryFunction;
    @Mock UserService userService;
    @Mock CourseMapping courseMapping;
    @Mock SyllabusMapping syllabusMapping;
    @Mock BatchesMapping batchesMapping;

    @InjectMocks CourseService courseService;

    private final UUID courseId = UUID.randomUUID();
    private final UUID instructorId = UUID.randomUUID();

    private MultipartFile image() {
        return new MockMultipartFile("img", "a.png", "image/png", new byte[]{1, 2, 3});
    }

    private MultipartFile emptyImage() {
        return new MockMultipartFile("img", "a.png", "image/png", new byte[0]);
    }

    private Course course() {
        return Course.builder().id(1L).publicId(courseId).title("N3").img("old.png").build();
    }

    // Lấy mã lỗi từ AppException để so sánh gọn hơn
    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    @Nested
    @DisplayName("Tìm kiếm khóa học")
    class Search {
        @Test
        @DisplayName("Chuỗi rỗng được chuyển thành null trước khi truy vấn")
        void emptyParamsBecomeNull() {
            courseService.getCourse("", "");
            verify(courseRepository).findByTitleAndType(null, null);
        }

        @Test
        @DisplayName("Giữ nguyên tham số khi có giá trị")
        void keepParams() {
            courseService.getCourse("N3", "JLPT");
            verify(courseRepository).findByTitleAndType("N3", "JLPT");
        }
    }

    @Nested
    @DisplayName("Tạo khóa học")
    class CreateCourse {
        @Test
        @DisplayName("Ảnh rỗng -> COURSES_IMAGE_EMPTY, không kiểm tra giảng viên và không upload")
        void emptyImage_throws() {
            CreateCourseRequest req = CreateCourseRequest.builder().publicInstructorId(instructorId).build();

            assertThatThrownBy(() -> courseService.createCourse(emptyImage(), req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_IMAGE_EMPTY));
            verifyNoInteractions(userService, cloudinaryFunction, courseRepository);
        }

        @Test
        @DisplayName("Giảng viên không tồn tại -> không upload ảnh thừa")
        void instructorNotFound_noUpload() {
            CreateCourseRequest req = CreateCourseRequest.builder().publicInstructorId(instructorId).build();
            when(userService.existingInstructor(instructorId))
                    .thenThrow(new AppException(ErrorCode.INSTRUCTOR_NOT_FOUND));

            assertThatThrownBy(() -> courseService.createCourse(image(), req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.INSTRUCTOR_NOT_FOUND));
            verifyNoInteractions(cloudinaryFunction, courseRepository);
        }

        @Test
        @DisplayName("Thành công: gán ảnh, giảng viên và lưu syllabus + batches gắn với khóa học")
        @SuppressWarnings("unchecked")
        void success_savesChildren() {
            CreateSyllabusRequest s1 = CreateSyllabusRequest.builder().title("Chặng 1").build();
            CreateCourseBatches b1 = CreateCourseBatches.builder().title("K15").build();
            CreateCourseRequest req = CreateCourseRequest.builder()
                    .publicInstructorId(instructorId)
                    .syllabus(List.of(s1))
                    .batches(List.of(b1))
                    .build();
            Instructor instructor = new Instructor();
            Course course = new Course();
            CourseSyllabus syllabus = new CourseSyllabus();
            CourseBatches batches = new CourseBatches();

            when(userService.existingInstructor(instructorId)).thenReturn(instructor);
            when(cloudinaryFunction.uploadImage(any())).thenReturn("http://img");
            when(courseMapping.toCourse(req)).thenReturn(course);
            when(syllabusMapping.toCourseSyllabus(s1)).thenReturn(syllabus);
            when(batchesMapping.toCourseBatches(b1)).thenReturn(batches);

            courseService.createCourse(image(), req);

            assertThat(course.getImg()).isEqualTo("http://img");
            assertThat(course.getInstructor()).isSameAs(instructor);
            verify(courseRepository).save(course);

            ArgumentCaptor<List<CourseSyllabus>> syllabusCaptor = ArgumentCaptor.forClass(List.class);
            verify(syllabusRepository).saveAll(syllabusCaptor.capture());
            assertThat(syllabusCaptor.getValue()).containsExactly(syllabus);
            assertThat(syllabus.getCourse()).isSameAs(course);

            ArgumentCaptor<List<CourseBatches>> batchesCaptor = ArgumentCaptor.forClass(List.class);
            verify(batchesRepository).saveAll(batchesCaptor.capture());
            assertThat(batchesCaptor.getValue()).containsExactly(batches);
            assertThat(batches.getCourse()).isSameAs(course);
        }

        @Test
        @DisplayName("Không có syllabus/batches -> không gọi saveAll")
        void noChildren_skipSaveAll() {
            CreateCourseRequest req = CreateCourseRequest.builder().publicInstructorId(instructorId).build();
            when(userService.existingInstructor(instructorId)).thenReturn(new Instructor());
            when(cloudinaryFunction.uploadImage(any())).thenReturn("http://img");
            when(courseMapping.toCourse(req)).thenReturn(new Course());

            courseService.createCourse(image(), req);

            verify(syllabusRepository, never()).saveAll(anyList());
            verify(batchesRepository, never()).saveAll(anyList());
        }
    }

    @Nested
    @DisplayName("Chi tiết khóa học")
    class Detail {
        @Test
        @DisplayName("Không tìm thấy -> COURSES_NOT_FOUND")
        void notFound() {
            when(courseRepository.findCourseDetail(courseId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> courseService.getCourseDetail(courseId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_NOT_FOUND));
        }

        @Test
        @DisplayName("Thành công: gộp syllabus, comment, batches và giảng viên vào response")
        void success_fillsChildren() {
            CourseDetailResponse detail = CourseDetailResponse.builder().id(1L).instructorId(9L).build();
            List<SyllabusResponse> syllabus = List.of(new SyllabusResponse());
            List<CommentResponse> comments = List.of(new CommentResponse());
            List<CourseBatchesResponse> batches = List.of(
                    new CourseBatchesResponse(UUID.randomUUID(), "K15", new Date(), "T3", 20L, 5L));
            InstructorResponse instructor = new InstructorResponse();

            when(courseRepository.findCourseDetail(courseId)).thenReturn(Optional.of(detail));
            when(syllabusRepository.findSyllabusByCourseId(1L)).thenReturn(syllabus);
            when(commentRepository.findCommentByCourseId(1L)).thenReturn(comments);
            when(batchesRepository.findBatchesByCourseId(1L)).thenReturn(batches);
            when(userService.findInstructorById(9L)).thenReturn(instructor);

            CourseDetailResponse result = courseService.getCourseDetail(courseId);

            assertThat(result.getSyllabusResponse()).isSameAs(syllabus);
            assertThat(result.getCommentResponse()).isSameAs(comments);
            assertThat(result.getBatchesResponses()).isSameAs(batches);
            assertThat(result.getInstructorResponse()).isSameAs(instructor);
        }
    }

    @Nested
    @DisplayName("Cập nhật / xóa khóa học")
    class UpdateDelete {
        @Test
        @DisplayName("Khóa học không tồn tại hoặc đã xóa mềm -> COURSES_NOT_FOUND")
        void update_courseNotFound() {
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> courseService.updateCourse(courseId, null, new UpdateCourseRequest()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_NOT_FOUND));
            verify(courseRepository, never()).save(any());
        }

        @Test
        @DisplayName("Trùng tiêu đề với khóa học khác -> COURSES_TITLE_DUPLICATED, không lưu")
        void update_duplicateTitle() {
            UpdateCourseRequest req = UpdateCourseRequest.builder().title("N3").build();
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course()));
            when(courseRepository.existsByTitleAndPublicIdNot("N3", courseId)).thenReturn(true);

            assertThatThrownBy(() -> courseService.updateCourse(courseId, image(), req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_TITLE_DUPLICATED));
            verify(courseRepository, never()).save(any());
            verifyNoInteractions(cloudinaryFunction, userService);
        }

        @Test
        @DisplayName("Không gửi ảnh -> giữ ảnh cũ, không upload")
        void update_withoutImage_keepsOldImage() {
            Course course = course();
            UpdateCourseRequest req = UpdateCourseRequest.builder().title("N3").publicInstructorId(instructorId).build();
            Instructor instructor = new Instructor();
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course));
            when(courseRepository.existsByTitleAndPublicIdNot("N3", courseId)).thenReturn(false);
            when(userService.existingInstructor(instructorId)).thenReturn(instructor);
            when(courseRepository.findCourseDetail(courseId))
                    .thenReturn(Optional.of(CourseDetailResponse.builder().id(1L).build()));

            courseService.updateCourse(courseId, null, req);

            assertThat(course.getImg()).isEqualTo("old.png");
            assertThat(course.getInstructor()).isSameAs(instructor);
            verify(courseMapping).updateCourse(course, req);
            verify(courseRepository).save(course);
            verifyNoInteractions(cloudinaryFunction);
        }

        @Test
        @DisplayName("Gửi ảnh mới -> upload và thay ảnh")
        void update_withImage_replacesImage() {
            Course course = course();
            UpdateCourseRequest req = UpdateCourseRequest.builder().title("N3").publicInstructorId(instructorId).build();
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course));
            when(userService.existingInstructor(instructorId)).thenReturn(new Instructor());
            when(cloudinaryFunction.uploadImage(any())).thenReturn("new.png");
            when(courseRepository.findCourseDetail(courseId))
                    .thenReturn(Optional.of(CourseDetailResponse.builder().id(1L).build()));

            courseService.updateCourse(courseId, image(), req);

            assertThat(course.getImg()).isEqualTo("new.png");
        }

        @Test
        @DisplayName("Xóa mềm: active = false và vẫn lưu lại bản ghi")
        void delete_softDelete() {
            Course course = course();
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course));

            courseService.deleteCourse(courseId);

            assertThat(course.getActive()).isFalse();
            verify(courseRepository).save(course);
            verify(courseRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("Lớp khai giảng")
    class Batches {
        @Test
        @DisplayName("Sĩ số hiện tại > tối đa -> COURSES_BATCHES_SIZE_INVALID, không truy vấn DB")
        void create_sizeInvalid() {
            CreateCourseBatchesRequest req = CreateCourseBatchesRequest.builder()
                    .publicCourseId(courseId).maxSize(10L).currentSize(11L).build();

            assertThatThrownBy(() -> courseService.createBatches(req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_BATCHES_SIZE_INVALID));
            verifyNoInteractions(courseRepository, batchesRepository);
        }

        @Test
        @DisplayName("Thành công: gắn khóa học, lưu và trả về response đúng dữ liệu")
        void create_success() {
            Course course = course();
            UUID batchesId = UUID.randomUUID();
            CreateCourseBatchesRequest req = CreateCourseBatchesRequest.builder()
                    .publicCourseId(courseId).maxSize(10L).currentSize(10L).build();
            CourseBatches batches = CourseBatches.builder().publicId(batchesId).title("K15")
                    .start(new Date()).schedule("T3").maxSize(10L).currentSize(10L).build();
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course));
            when(batchesMapping.toCourseBatches(req)).thenReturn(batches);

            CourseBatchesResponse result = courseService.createBatches(req);

            assertThat(batches.getCourse()).isSameAs(course);
            verify(batchesRepository).save(batches);
            assertThat(result.getPublicBatchesId()).isEqualTo(batchesId);
            assertThat(result.getBatchesTitle()).isEqualTo("K15");
            assertThat(result.getCurrentSize()).isEqualTo(10L);
        }

        @Test
        @DisplayName("Cập nhật lớp không tồn tại -> COURSES_BATCHES_NOT_FOUND")
        void update_notFound() {
            UUID batchesId = UUID.randomUUID();
            UpdateCourseBatchesRequest req = UpdateCourseBatchesRequest.builder().maxSize(10L).currentSize(1L).build();
            when(batchesRepository.findByPublicIdAndCourseActiveTrue(batchesId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> courseService.updateBatches(batchesId, req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_BATCHES_NOT_FOUND));
            verify(batchesRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Lộ trình (syllabus)")
    class Syllabus {
        @Test
        @DisplayName("Thêm chặng: gắn khóa học và map đúng response")
        void create_success() {
            Course course = course();
            UUID syllabusId = UUID.randomUUID();
            CreateCourseSyllabusRequest req = new CreateCourseSyllabusRequest();
            req.setPublicCourseId(courseId);
            CourseSyllabus syllabus = CourseSyllabus.builder().publicId(syllabusId)
                    .stageLabel("Chặng 1").title("Nhập môn").content("...").build();
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course));
            when(syllabusMapping.toCourseSyllabus(req)).thenReturn(syllabus);

            SyllabusResponse result = courseService.createSyllabus(req);

            assertThat(syllabus.getCourse()).isSameAs(course);
            verify(syllabusRepository).save(syllabus);
            assertThat(result.getPublicSyllabusId()).isEqualTo(syllabusId);
            assertThat(result.getSyllabusTitle()).isEqualTo("Nhập môn");
        }

        @Test
        @DisplayName("Xóa chặng không tồn tại -> COURSES_SYLLABUS_NOT_FOUND")
        void delete_notFound() {
            UUID syllabusId = UUID.randomUUID();
            when(syllabusRepository.findByPublicIdAndCourseActiveTrue(syllabusId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> courseService.deleteSyllabus(syllabusId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_SYLLABUS_NOT_FOUND));
            verify(syllabusRepository, never()).delete(any());
        }
    }
}
