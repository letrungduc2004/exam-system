package com.example.exam_system.features.account.mapper;

import com.example.exam_system.features.account.dto.response.MailResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.mail.SimpleMailMessage;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface MailMapping {

    @Mapping(target = "recipient", source = "to")
    @Mapping(target = "title", source = "subject")
    @Mapping(target = "content", source = "text")
    MailResponse toMailResponse(SimpleMailMessage message);
}
