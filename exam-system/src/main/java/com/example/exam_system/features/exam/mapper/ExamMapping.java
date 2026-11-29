package com.example.exam_system.features.exam.mapper;

import com.example.exam_system.features.exam.dto.request.ExamRequest;
import com.example.exam_system.features.exam.dto.response.ExamResponse;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.repository.projection.ExamProjection;
import org.mapstruct.*;

import java.text.DecimalFormat;
import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ExamMapping {

    // Mapping for create
    Exam toExam(ExamRequest exam);

    // Mapping for update
    void toUpdateExam(@MappingTarget Exam exam, ExamRequest request);


    default ExamResponse toExamResponse(ExamProjection projection) {
        if (projection == null) {
            return null;
        }
        ExamResponse response = new ExamResponse();
        response.setPublicExamId(projection.getPublicExamId());
        response.setTitle(projection.getTitle());
        response.setExamType(projection.getExamType());
        response.setDuration(projection.getDuration());
        response.setLevel(projection.getLevel());
        response.setDifficulty(definedDifficult(projection.getDifficulty()));
        response.setPrice(definedPrice(projection.getPrice()));
        response.setIsPurchased(Boolean.TRUE.equals(projection.getIsActive()));
        response.setDiscription(projection.getDiscription());
        response.setStart(projection.getStart());
        response.setUserCount(definedUserCount(projection.getUserCount()));
        return response;
    }

    default String definedDifficult(Integer difficult) {
        if (difficult == 1) {
            return "Dễ";
        } else if (difficult == 2) {
            return "Trung bình";
        } else {
            return "Khó";
        }
    }


    // Chỉ định dạng giá thật; trạng thái "đã mua" trả riêng ở isPurchased.
    // Trước đây bài đã mua bị đổi thành "miễn phí" -> danh sách sort theo giá trông như sai thứ tự.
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
