package com.example.exam_system.features.exam.mapper;

import com.example.exam_system.features.exam.dto.response.*;
import com.example.exam_system.features.exam.repository.projection.ExamDetailProjection;
import org.mapstruct.*;

import java.text.DecimalFormat;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ExamDetailMapping {

    default ExamDetailResponse toExamDetailResponse(ExamDetailProjection projection) {
        if (projection == null) {
            return null;
        }
        ExamDetailResponse examDetail = new ExamDetailResponse();
        examDetail.setPublicExamId(projection.getPublicExamId());
        examDetail.setTitle(projection.getTitle());
        examDetail.setExamType(projection.getExamType());
        examDetail.setDuration(projection.getDuration());
        examDetail.setLevel(projection.getLevel());
        examDetail.setDifficulty(definedDifficulty(projection.getDifficulty()));
        examDetail.setPrice(definedPrice(projection.getPrice()));
        examDetail.setIsPurchased(Boolean.TRUE.equals(projection.getIsActive()));
        examDetail.setDiscription(projection.getDiscription());
        examDetail.setStart(projection.getStart());
        examDetail.setUserCount(definedUserCount(projection.getUserCount()));
        examDetail.setTotalQuestion(projection.getTotalQuestion());
        examDetail.setMaxScore(projection.getMaxScore());
        return examDetail;
    }

    default String definedDifficulty(Integer difficult) {
        if (difficult == null)
            return "Không xác định";
        if (difficult == 1) {
            return "Dễ";
        } else if (difficult == 2) {
            return "Trung bình";
        } else {
            return "Khó";
        }
    }

    // Chỉ định dạng giá thật; trạng thái "đã mua" trả riêng ở isPurchased.
    // Trước đây bài đã mua bị đổi thành "miễn phí" → danh sách sort theo giá trông như sai thứ tự.
    default String definedPrice(Double price) {
        if (price == null) {
            return "N/A";
        }
        String formatted = "";
        if (price != 0) {
            DecimalFormat formatter = new DecimalFormat("#,###");
            formatted = formatter.format(price);
        } else {
            formatted = "miễn phí";
        }
        return formatted;
    }

    default String definedUserCount(Long number) {
        if (number == null) {
            return "N/A";
        }
        if (number < 1000) {
            return String.valueOf(number);
        }
        if (number < 1_000_000) {
            double value = number / 1000.0;
            if (value == (long) value) {
                return (long) value + "k";
            }
            return String.format("%.1fk", value);
        }
        return String.valueOf(number);
    }
}
