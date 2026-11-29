package com.example.exam_system.features.course.dto.response;

import jakarta.persistence.Column;
import lombok.*;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private UUID publicCourseId;
    private String title; // Tên khóa học
    private String type; // loại
    private String img; // hình minh họa
    private String start; // khai giảng
    private String schedule; // lịch học
    private String timeSlot; // Thời gian
    private Long size; // sĩ số
    private String price; // giá
    private Double evaluate;
    private String userCount;
    // teacher
    private String teacherName; // giáo viên

    public CourseResponse(UUID publicCourseId, String title, String type, String img, Date start, String schedule, String timeSlot, Long size, Double price,Double evaluate, Long userCount, String teacherName) {
        this.publicCourseId = publicCourseId;
        this.title = title;
        this.type = type;
        this.img = img;
        this.start = formatDate(start);
        this.schedule = schedule;
        this.timeSlot = timeSlot;
        this.size = size;
        this.price = definedPrice(price);
        this.evaluate = evaluate;
        this.userCount = definedUserCount(userCount);
        this.teacherName = teacherName;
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
