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
    public void updateUser(PasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = findByUserName(authentication.getName());

        // Kiểm tra password có đúng không
        boolean isMatches = passwordEncoder.matches(request.getOldPassword(), user.getPassword());
        if (!isMatches) {
            throw new AppException(ErrorCode.PASSWORD_INVALID);
        }
        // Kiểm tra confirmPassword
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();
        if (!password.equals(confirmPassword)) {
            throw new AppException(ErrorCode.CONFIRM_PASSWORD);
        }
        user.setPassword(passwordEncoder.encode(password));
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
}
