package com.example.exam_system.features.home_page.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.common.enums.HomepagePeriod;
import com.example.exam_system.features.home_page.dto.response.HomepageResponse;
import com.example.exam_system.features.home_page.service.HomepageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HomepageController {

    private final HomepageService homepageService;

    // ADMIN: dữ liệu Dashboard tổng quan
    // period: LAST_7_DAYS | LAST_30_DAYS (mặc định) | THIS_YEAR
    @GetMapping("/admin/homepage")
    public APIResponse<HomepageResponse> getHomepage(
            @RequestParam(name = "period", required = false, defaultValue = "LAST_30_DAYS") HomepagePeriod period) {
        APIResponse<HomepageResponse> apiResponse = APIResponse.<HomepageResponse>builder()
                .code(1000)
                .message("Dữ liệu bảng điều khiển")
                .data(homepageService.getHomepage(period))
                .build();
        return apiResponse;
    }
}
