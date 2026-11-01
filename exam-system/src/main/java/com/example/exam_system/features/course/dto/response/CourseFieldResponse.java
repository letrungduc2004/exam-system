package com.example.exam_system.features.course.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
public class CourseFieldResponse {
    private UUID publicCourseId;
    private String title;
    private String type;
    private String price;
    private Double evaluate;
    private String userCount;
    // teacher
    private String teacherName;
    private String skill;
    public CourseFieldResponse(UUID publicCourseId, String title, String type,  Double price, Double evaluate, Long userCount, String teacherName, String skill) {
        this.publicCourseId = publicCourseId;
        this.title = title;
        this.type = type;
        this.price = definedPrice(price);
        this.evaluate = evaluate;
        this.userCount = definedUserCount(userCount);
        this.teacherName = teacherName;
        this.skill = skill;
    }

    public String definedPrice(Double price) {
        if (price == null) {
            return "N/A";
        }
        String formatted = "";
        if (price != 0) {
            DecimalFormat formatter = new DecimalFormat("#,###");
            formatted = formatter.format(price);
        }
        return formatted;
    }

    public String definedUserCount(Long number) {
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

    public String formatDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        return formatter.format(date);
    }
}
