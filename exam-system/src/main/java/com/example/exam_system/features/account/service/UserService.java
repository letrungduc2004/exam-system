package com.example.exam_system.features.account.service;

import com.example.exam_system.common.utils.cloudinary.CloudinaryFunction;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.PasswordRequest;
import com.example.exam_system.features.account.dto.request.UserRequest;
import com.example.exam_system.features.account.dto.request.UserStatusRequest;
import com.example.exam_system.features.account.dto.response.*;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.mapper.UserMapping;
import com.example.exam_system.features.account.repository.InstructorRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.time.ZoneId;
import java.time.LocalDate;
import java.io.IOException;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final InstructorRepository instructorRepository;
    private final UserMapping userMapping;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryFunction cloudinaryFunction;


    @Transactional(rollbackFor = Exception.class)
    public UserInforResponse getInformation() {
        Authentication holder = SecurityContextHolder.getContext().getAuthentication();
        String userName = holder.getName();
        User user = findByUserName(userName);

        return UserInforResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public UserInforResponse updateUser(PasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = findByUserName(authentication.getName());

        String oldPassword = request.getOldPassword();
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();
        boolean changeName = request.getFullName() != null;
        boolean changePassword = hasText(oldPassword) || hasText(password) || hasText(confirmPassword);
        if (!changeName && !changePassword) {
            throw new AppException(ErrorCode.UPDATE_INFO_EMPTY);
        }

        // Đổi mật khẩu: kiểm tra trước để không đổi tên nửa chừng khi mật khẩu sai
        if (changePassword) {
            if (!hasText(oldPassword) || !hasText(password)) {
                throw new AppException(ErrorCode.PASSWORD_EMPTY);
            }
            if (!hasText(confirmPassword)) {
                throw new AppException(ErrorCode.CONFIRM_PASSWORD_EMPTY);
            }
            // Kiểm tra password có đúng không
            boolean isMatches = passwordEncoder.matches(oldPassword, user.getPassword());
            if (!isMatches) {
                throw new AppException(ErrorCode.PASSWORD_INVALID);
            }
            // Kiểm tra confirmPassword
            if (!password.equals(confirmPassword)) {
                throw new AppException(ErrorCode.CONFIRM_PASSWORD);
            }
        }

        // Đổi họ tên
        if (changeName) {
            String fullName = request.getFullName().trim().replaceAll("\\s+", " ");
            if (fullName.isEmpty()) {
                throw new AppException(ErrorCode.FULLNAME_EMPTY);
            }
            if (fullName.length() > 100) {
                throw new AppException(ErrorCode.FULLNAME_TOO_LONG);
            }
            user.setFullName(fullName);
        }

        if (changePassword) {
            user.setPassword(passwordEncoder.encode(password));
        }

        UserInforResponse response = UserInforResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .build();
        return response;
    }

    private boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

    @Transactional(rollbackFor = Exception.class)
    public void createInstructor(MultipartFile avatar, InstructorRequest request) {
        String urlImg = cloudinaryFunction.uploadImage(avatar);
        Instructor mapping = userMapping.toInstructor(request);
        mapping.setAvatar(urlImg);
        instructorRepository.save(mapping);
    }

    // ADMIN: khóa / mở khóa tài khoản
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateStatus(UUID userId, UserStatusRequest request) {
        User user = existingUser(userId);

        // Không cho admin tự khóa chính mình (sẽ không còn ai mở khóa được)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!request.getStatus() && user.getUserName().equals(authentication.getName())) {
            throw new AppException(ErrorCode.CANNOT_LOCK_YOURSELF);
        }

        user.setStatus(request.getStatus());
        return userMapping.toUserResponse(user);
    }

    public Page<AccountInfoResponse> getAccountInfo(String name,Boolean status, Pageable pageable) {
        Page<User> u = userRepository.getAccountInfo(name,status, pageable);
        // Mapping dữ liệu
        List<AccountInfoResponse> mapping = userMapping.toListAccountInfoResponse(u.getContent());
        return new PageImpl<>(mapping, u.getPageable(), u.getTotalElements());
    }

    public User existingUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return user;
    }

    public Instructor existingInstructor(UUID publicInstructorId) {
        Instructor instructor = instructorRepository.findByPublicId(publicInstructorId)
                .orElseThrow(() -> new AppException(ErrorCode.INSTRUCTOR_NOT_FOUND));
        return instructor;
    }

    public List<InstructorSummaryResponse> getInstructors() {
        return instructorRepository.getInstructors();
    }

    public InstructorResponse findInstructorById(Long id) {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.INSTRUCTOR_NOT_FOUND));
        return userMapping.toInstructorResponse(instructor);
    }

    public InstructorFieldResponse findInstructorFieldById(Long id) {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.INSTRUCTOR_NOT_FOUND));
        return userMapping.toInstructorFieldResponse(instructor);
    }

    public User findByUserName(String userName) {
        User user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return user;
    }

    // ===== ADMIN: Dashboard (feature homepage) =====
    // createdAt chỉ lưu ngày nên lọc theo khoảng ngày [from, toExclusive)
    @PreAuthorize("hasRole('ADMIN')")
    public long countNewUsers(LocalDate from, LocalDate toExclusive) {
        return userRepository.countNewUsers(java.sql.Date.valueOf(from), java.sql.Date.valueOf(toExclusive));
    }

    // Số tài khoản mới gom theo ngày tạo
    @PreAuthorize("hasRole('ADMIN')")
    public Map<LocalDate, Long> getNewUsersByDay(LocalDate from, LocalDate toExclusive) {
        List<Date> dates = userRepository.findNewUserDatesBetween(
                java.sql.Date.valueOf(from), java.sql.Date.valueOf(toExclusive));
        Map<LocalDate, Long> result = new HashMap<>();
        for (Date date : dates) {
            LocalDate day = toLocalDate(date);
            if (day == null) {
                continue;
            }
            Long current = result.get(day);
            result.put(day, current == null ? 1L : current + 1);
        }
        return result;
    }

    // Tài khoản đăng ký gần nhất
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getLatestUsers(int limit) {
        return userRepository.findLatestUsers(PageRequest.of(0, limit));
    }

    // java.sql.Date không hỗ trợ toInstant() nên phải tách trường hợp
    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate();
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
