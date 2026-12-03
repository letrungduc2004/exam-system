package com.example.exam_system.features.course.service;

import com.example.exam_system.common.enums.SaleStatus;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateSaleCourseRequest;
import com.example.exam_system.features.course.dto.response.SaleDetailResponse;
import com.example.exam_system.features.course.dto.response.SaleResponse;
import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.SaleCourses;
import com.example.exam_system.features.course.mapper.SaleCourseMapping;
import com.example.exam_system.features.course.repository.BatchesRepository;
import com.example.exam_system.features.course.repository.CourseRepository;
import com.example.exam_system.features.course.repository.SaleCourseRepository;
import com.example.exam_system.features.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SaleCourseService {
    private final SaleCourseRepository saleCourseRepository;
    private final CourseRepository courseRepository;
    private final AuthenticationService authenticationService;
    private final SaleCourseMapping saleCourseMapping;
    private final NotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public void saleCourseBatches(CreateSaleCourseRequest request) {
        try {
            SaleCourses mapping = saleCourseMapping.toSaleCourses(request);
            mapping.setSaleStatus(SaleStatus.PENDING.name()); // Trạng thái mặc định chờ tư vấn
            Course course = courseRepository.findByPublicIdAndActiveTrue(request.getPublicCourseId()).orElseThrow(()
                    -> new AppException(ErrorCode.COURSES_NOT_FOUND));
            mapping.setCourse(course);
            saleCourseRepository.save(mapping);

            // Gửi thông báo hệ thống cho Admin
            User user = authenticationService.adminInfo();
            String message = "Khách hàng " + request.getUserName() + " đã đăng kí khóa học";
            notificationService.pushNotification(message, user);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.COURSES_SALES_DUPLICATED);
        }
    }


   @Transactional(rollbackFor = Exception.class)
    public Page<SaleResponse> getSaleInformation(String customerName, String status,
                                                 Pageable pageable) {
        Page<SaleCourses>  sales = saleCourseRepository.getSaleInformation(customerName, status, pageable);
        List<SaleResponse> mapping = new ArrayList<>();
        for(SaleCourses c : sales.getContent()){
            SaleResponse s = SaleResponse.builder()
                    .publicId(c.getPublicId())
                    .coursesTitle(c.getCourse().getTitle())
                    .userName(c.getUserName())
                    .phoneNumber(c.getPhoneNumber())
                    .timeSale(c.getTimeSale())
                    .saleStatus(c.getSaleStatus())
                    .build();
            mapping.add(s);
        }
       return new PageImpl<>(mapping, sales.getPageable(), sales.getTotalElements());
    }

    // Chi tiết thông tin khách hàng cần tư vấn
    @Transactional(readOnly = true)
    public SaleDetailResponse getSaleDetail(UUID salesId) {
        SaleCourses sale = saleCourseRepository.findDetailByPublicId(salesId).orElseThrow(()
                -> new AppException(ErrorCode.SALE_NOT_FOUND));
        return SaleDetailResponse.builder()
                .publicId(sale.getPublicId())
                .userName(sale.getUserName())
                .phoneNumber(sale.getPhoneNumber())
                .coursesTitle(sale.getCourse().getTitle())
                .timeSale(sale.getTimeSale())
                .saleStatus(sale.getSaleStatus())
                .description(sale.getDescription())
                .saleInformation(sale.getSaleInformation())
                .build();
    }

    // Cập nhật trạng thái tư vấn, nhu cầu học viên, ghi chú cuộc gọi
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleInformation(UUID salesId, UpdateSaleCourseRequest request) {
        SaleCourses sale = saleCourseRepository.findByPublicId(salesId).orElseThrow(()
                -> new AppException(ErrorCode.SALE_NOT_FOUND));
        SaleStatus status;
        try {
            status = SaleStatus.valueOf(request.getSaleStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException(ErrorCode.SALE_STATUS_INVALID);
        }
        sale.setSaleStatus(status.name());
        sale.setDescription(request.getDescription());
        sale.setSaleInformation(request.getSaleInformation());
        saleCourseRepository.save(sale);
    }
}
