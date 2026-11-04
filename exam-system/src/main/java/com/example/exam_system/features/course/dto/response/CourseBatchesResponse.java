package com.example.exam_system.features.course.dto.response;

import jakarta.persistence.Column;
import lombok.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
public class CourseBatchesResponse {
    private UUID publicBatchesId; // Mã lớp khai giảng
    private String batchesTitle; // Lớp N3 - K15
    private String start; // khai giảng 20/09
    private String schedule; // Tối 3,5,7 - (19:30 - 21:30)
    private Long maxSize; // Sĩ số tối đa
    private Long currentSize; // Sĩ số hiện tại

    public CourseBatchesResponse(UUID publicBatchesId, String batchesTitle, Date start, String schedule, Long maxSize, Long currentSize) {
        this.publicBatchesId = publicBatchesId;
        this.batchesTitle = batchesTitle;
        this.start = formatDate(start);
        this.schedule = schedule;
        this.maxSize = maxSize;
        this.currentSize = currentSize;
    }

    public String formatDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        return formatter.format(date);
    }
}
