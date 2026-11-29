package com.example.exam_system.features.account.controller;

import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.PasswordRequest;
import com.example.exam_system.features.account.dto.request.UserRequest;
import com.example.exam_system.features.account.dto.request.UserStatusRequest;
import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.account.dto.response.AccountInfoResponse;
import com.example.exam_system.features.account.dto.response.InstructorSummaryResponse;
import com.example.exam_system.features.account.dto.response.UserInforResponse;
import com.example.exam_system.features.account.dto.response.UserResponse;
import com.example.exam_system.features.account.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;


    @GetMapping("/user-info")
    public APIResponse<UserInforResponse> getMyInfo() {
        APIResponse<UserInforResponse> response = APIResponse.<UserInforResponse>builder()
                .code(1000)
                .message("Get User Information")
                .data(userService.getInformation())
                .build();
        return response;
    }


    // Cập nhật họ tên và/hoặc mật khẩu của tài khoản đang đăng nhập
    @PatchMapping("/user-info")
    public APIResponse<UserInforResponse> updateInfo(@RequestBody @Valid PasswordRequest request) {
        APIResponse<UserInforResponse> response = APIResponse.<UserInforResponse>builder()
                .code(1000)
                .message("Cập nhật thông tin thành công")
                .data(userService.updateUser(request))
                .build();
        return response;
    }

    @GetMapping("/instructors")
    public APIResponse<List<InstructorSummaryResponse>> getInstructors() {
        APIResponse<List<InstructorSummaryResponse>> response = APIResponse.<List<InstructorSummaryResponse>>builder()
                .code(1000)
                .message("Danh sách giảng viên")
                .data(userService.getInstructors())
                .build();
        return response;
    }

    @PostMapping(value = "/instructors", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public APIResponse<Void> createInstructor(
            @RequestPart("avatar") MultipartFile avatar,
            @RequestPart(name = "information") InstructorRequest request) {
        userService.createInstructor(avatar, request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Create Success")
                .build();
        return response;
    }

    // ADMIN: khóa (status = false) / mở khóa (status = true) tài khoản
    @PatchMapping("/admin/users/{userId}/status")
    public APIResponse<UserResponse> updateStatus(@PathVariable(name = "userId") UUID userId,
                                                  @RequestBody @Valid UserStatusRequest request) {
        APIResponse<UserResponse> response = APIResponse.<UserResponse>builder()
                .code(1000)
                .message("Cập nhật trạng thái tài khoản thành công")
                .data(userService.updateStatus(userId, request))
                .build();
        return response;
    }


    // Danh sách học viên
    @GetMapping("/admin/user-info")
    public APIResponse<Page<AccountInfoResponse>> getAccountInfo(@RequestParam(required = false) String name,
                                                                 @RequestParam(required = false) Boolean status,
                                                                 Pageable pageable) {
        APIResponse<Page<AccountInfoResponse>> response = APIResponse.<Page<AccountInfoResponse>>builder()
                .code(1000)
                .message("Danh sách học viên")
                .data(userService.getAccountInfo(name,status, pageable))
                .build();
        return response;
    }


}
