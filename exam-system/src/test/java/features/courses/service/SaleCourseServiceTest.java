package features.courses.service;

import com.example.exam_system.common.enums.SaleStatus;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateSaleCourseRequest;
import com.example.exam_system.features.course.dto.response.SaleDetailResponse;
import com.example.exam_system.features.course.dto.response.SaleResponse;
import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.SaleCourses;
import com.example.exam_system.features.course.mapper.SaleCourseMapping;
import com.example.exam_system.features.course.repository.CourseRepository;
import com.example.exam_system.features.course.repository.SaleCourseRepository;
import com.example.exam_system.features.course.service.SaleCourseService;
import com.example.exam_system.features.notification.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleCourseServiceTest {

    @Mock SaleCourseRepository saleCourseRepository;
    @Mock CourseRepository courseRepository;
    @Mock AuthenticationService authenticationService;
    @Mock SaleCourseMapping saleCourseMapping;
    @Mock NotificationService notificationService;

    @InjectMocks SaleCourseService saleCourseService;

    private final UUID courseId = UUID.randomUUID();
    private final UUID saleId = UUID.randomUUID();

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    private SaleCourses sale() {
        return SaleCourses.builder()
                .publicId(saleId)
                .userName("Nguyễn Văn A")
                .phoneNumber("0900000000")
                .timeSale("Tối thứ 2")
                .saleStatus(SaleStatus.PENDING.name())
                .description("Muốn học N3")
                .saleInformation("Đã gọi lần 1")
                .course(Course.builder().title("JLPT N3").build())
                .build();
    }

    @Nested
    @DisplayName("Đăng kí tư vấn khóa học")
    class Register {
        private final CreateSaleCourseRequest request = CreateSaleCourseRequest.builder()
                .userName("Nguyễn Văn A").phoneNumber("0900000000").publicCourseId(courseId).build();

        @Test
        @DisplayName("Thành công: trạng thái PENDING, gắn khóa học, lưu và báo cho admin")
        void success_notifiesAdmin() {
            SaleCourses mapping = new SaleCourses();
            Course course = new Course();
            User admin = new User();
            when(saleCourseMapping.toSaleCourses(request)).thenReturn(mapping);
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(course));
            when(authenticationService.adminInfo()).thenReturn(admin);

            saleCourseService.saleCourseBatches(request);

            assertThat(mapping.getSaleStatus()).isEqualTo("PENDING");
            assertThat(mapping.getCourse()).isSameAs(course);
            verify(saleCourseRepository).save(mapping);
            verify(notificationService)
                    .pushNotification("Khách hàng Nguyễn Văn A đã đăng kí khóa học", admin);
        }

        @Test
        @DisplayName("Khóa học không tồn tại -> COURSES_NOT_FOUND, không lưu và không gửi thông báo")
        void courseNotFound() {
            when(saleCourseMapping.toSaleCourses(request)).thenReturn(new SaleCourses());
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> saleCourseService.saleCourseBatches(request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_NOT_FOUND));
            verify(saleCourseRepository, never()).save(any());
            verifyNoInteractions(notificationService);
        }

        @Test
        @DisplayName("Vi phạm ràng buộc DB (đăng kí trùng) -> COURSES_SALES_DUPLICATED")
        void duplicated() {
            when(saleCourseMapping.toSaleCourses(request)).thenReturn(new SaleCourses());
            when(courseRepository.findByPublicIdAndActiveTrue(courseId)).thenReturn(Optional.of(new Course()));
            when(saleCourseRepository.save(any())).thenThrow(new DataIntegrityViolationException("dup"));

            assertThatThrownBy(() -> saleCourseService.saleCourseBatches(request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.COURSES_SALES_DUPLICATED));
            verifyNoInteractions(notificationService);
        }
    }

    @Nested
    @DisplayName("Danh sách / chi tiết tư vấn")
    class Query {
        @Test
        @DisplayName("Danh sách: map đúng dữ liệu và giữ nguyên thông tin phân trang")
        void list_mapsPage() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<SaleCourses> page = new PageImpl<>(List.of(sale()), pageable, 25);
            when(saleCourseRepository.getSaleInformation("A", "PENDING", pageable)).thenReturn(page);

            Page<SaleResponse> result = saleCourseService.getSaleInformation("A", "PENDING", pageable);

            assertThat(result.getTotalElements()).isEqualTo(25);
            assertThat(result.getPageable()).isEqualTo(pageable);
            assertThat(result.getContent()).hasSize(1);
            SaleResponse item = result.getContent().get(0);
            assertThat(item.getPublicId()).isEqualTo(saleId);
            assertThat(item.getCoursesTitle()).isEqualTo("JLPT N3");
            assertThat(item.getUserName()).isEqualTo("Nguyễn Văn A");
            assertThat(item.getSaleStatus()).isEqualTo("PENDING");
        }

        @Test
        @DisplayName("Chi tiết: trả về đủ mô tả và ghi chú cuộc gọi")
        void detail_success() {
            when(saleCourseRepository.findDetailByPublicId(saleId)).thenReturn(Optional.of(sale()));

            SaleDetailResponse result = saleCourseService.getSaleDetail(saleId);

            assertThat(result.getCoursesTitle()).isEqualTo("JLPT N3");
            assertThat(result.getDescription()).isEqualTo("Muốn học N3");
            assertThat(result.getSaleInformation()).isEqualTo("Đã gọi lần 1");
        }

        @Test
        @DisplayName("Chi tiết không tồn tại -> SALE_NOT_FOUND")
        void detail_notFound() {
            when(saleCourseRepository.findDetailByPublicId(saleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> saleCourseService.getSaleDetail(saleId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.SALE_NOT_FOUND));
        }
    }

    @Nested
    @DisplayName("Cập nhật thông tin tư vấn")
    class Update {
        @Test
        @DisplayName("Trạng thái có khoảng trắng / chữ thường được chuẩn hóa và lưu")
        void normalizesStatus() {
            SaleCourses sale = sale();
            UpdateSaleCourseRequest req = UpdateSaleCourseRequest.builder()
                    .saleStatus("  enrolled ").description("Học N2").saleInformation("Đã chốt").build();
            when(saleCourseRepository.findByPublicId(saleId)).thenReturn(Optional.of(sale));

            saleCourseService.updateSaleInformation(saleId, req);

            assertThat(sale.getSaleStatus()).isEqualTo("ENROLLED");
            assertThat(sale.getDescription()).isEqualTo("Học N2");
            assertThat(sale.getSaleInformation()).isEqualTo("Đã chốt");
            verify(saleCourseRepository).save(sale);
        }

        @Test
        @DisplayName("Trạng thái không hợp lệ -> SALE_STATUS_INVALID, dữ liệu không bị thay đổi")
        void invalidStatus() {
            SaleCourses sale = sale();
            UpdateSaleCourseRequest req = UpdateSaleCourseRequest.builder()
                    .saleStatus("DONE").description("khác").build();
            when(saleCourseRepository.findByPublicId(saleId)).thenReturn(Optional.of(sale));

            assertThatThrownBy(() -> saleCourseService.updateSaleInformation(saleId, req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.SALE_STATUS_INVALID));
            assertThat(sale.getSaleStatus()).isEqualTo("PENDING");
            assertThat(sale.getDescription()).isEqualTo("Muốn học N3");
            verify(saleCourseRepository, never()).save(any());
        }

        @Test
        @DisplayName("Bản ghi không tồn tại -> SALE_NOT_FOUND")
        void notFound() {
            when(saleCourseRepository.findByPublicId(saleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> saleCourseService.updateSaleInformation(saleId,
                    UpdateSaleCourseRequest.builder().saleStatus("PENDING").build()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.SALE_NOT_FOUND));
        }
    }
}
