package com.example.exam_system.features.payment.mapper;

import com.example.exam_system.features.payment.dto.request.SePayWebhookRequest;
import com.example.exam_system.features.payment.entity.TransactionDetail;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TransactionMapping {

    TransactionDetail toTransaction(SePayWebhookRequest request);
}
