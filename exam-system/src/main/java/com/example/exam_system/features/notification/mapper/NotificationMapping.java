package com.example.exam_system.features.notification.mapper;

import com.example.exam_system.features.notification.dto.response.NotificationResponse;
import com.example.exam_system.features.notification.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NotificationMapping {
    @Mapping(target = "message", source = "content")
    @Mapping(target = "read", source = "read")
    NotificationResponse toNotiResponse(Notification n);

    List<NotificationResponse> toNotiListResponse(List<Notification> n);
}
