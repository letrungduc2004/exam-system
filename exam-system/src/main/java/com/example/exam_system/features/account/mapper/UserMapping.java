package com.example.exam_system.features.account.mapper;

import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.UserRequest;
import com.example.exam_system.features.account.dto.response.AccountInfoResponse;
import com.example.exam_system.features.account.dto.response.InstructorFieldResponse;
import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.example.exam_system.features.account.dto.response.UserResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapping {

    // Mapping UserRequest => User
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toUser(UserRequest userRequest);

    UserResponse toUserResponse(User user);

    // NullValuePropertyMappingStrategy bỏ qua các field null (field request không gửi)
    @Mapping(target = "status", ignore = true)
    void toMappingUpdate(@MappingTarget User user, UserRequest request);

    Instructor toInstructor(InstructorRequest request);

    @Mapping(source = "publicId", target = "publicInstructorId")
    InstructorResponse toInstructorResponse(Instructor instructor);

    InstructorFieldResponse toInstructorFieldResponse(Instructor instructor);

    AccountInfoResponse toAccountInfoResponse(User u);
    List<AccountInfoResponse> toListAccountInfoResponse(List<User> u);
}
