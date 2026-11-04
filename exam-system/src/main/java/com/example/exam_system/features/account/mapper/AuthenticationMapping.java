package com.example.exam_system.features.account.mapper;

import com.example.exam_system.features.account.dto.request.InstructorRequest;
import com.example.exam_system.features.account.dto.request.RegisterRequest;
import com.example.exam_system.features.account.dto.response.RegisterResponse;
import com.example.exam_system.features.account.entity.Instructor;
import com.example.exam_system.features.account.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AuthenticationMapping {

    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toUser(RegisterRequest request);

    RegisterResponse toAuthenticationResponse(User user);
}
