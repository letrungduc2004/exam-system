package com.example.exam_system.features.account.controller;

import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.PasswordRequest;
import com.example.exam_system.features.account.dto.request.UserRequest;
import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.account.dto.response.UserInforResponse;
import com.example.exam_system.features.account.dto.response.UserResponse;
import com.example.exam_system.features.account.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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


    @PatchMapping("/user-info")
    public APIResponse<Void> updateUser(@RequestBody @Valid PasswordRequest request) {
        userService.updateUser(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đổi mật khẩu thành công")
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
}
