package com.example.exam_system.features.home_page.service;

import com.example.exam_system.common.enums.HomepagePeriod;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.course.entity.Course;
import com.example.exam_system.features.course.entity.CourseBatches;
import com.example.exam_system.features.course.service.CourseService;
import com.example.exam_system.features.exam_attempt.entity.ExamAttempt;
import com.example.exam_system.features.exam_attempt.service.ExamAttemptService;
import com.example.exam_system.features.home_page.dto.response.*;
import com.example.exam_system.features.news.entity.NewsComment;
import com.example.exam_system.features.news.service.NewsService;
import com.example.exam_system.features.payment.dto.response.AdminTransactionResponse;
import com.example.exam_system.features.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Dashboard admin: chỉ lấy dữ liệu qua service của các feature khác, không gọi repository trực tiếp
@Service
@RequiredArgsConstructor
public class HomepageService {

    private static final int LATEST_ORDER_LIMIT = 5;
    private static final int OPEN_BATCH_LIMIT = 3;
    private static final int ACTIVITY_LIMIT = 6;
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("dd/MM");

    private final OrderService orderService;
    private final UserService userService;
    private final ExamAttemptService examAttemptService;
    private final CourseService courseService;
    private final NewsService newsService;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public HomepageResponse getHomepage(HomepagePeriod period) {
        if (period == null) {
            period = HomepagePeriod.LAST_30_DAYS;
        }

        // Kỳ hiện tại [fromDate, toDate) và kỳ trước [prevFrom, prevTo) cùng độ dài
        LocalDate today = LocalDate.now();
        LocalDate toDate = today.plusDays(1);
        LocalDate fromDate;
        LocalDate prevFrom;
        LocalDate prevTo;
        switch (period) {
            case LAST_7_DAYS:
                fromDate = today.minusDays(6);
                prevFrom = fromDate.minusDays(7);
                prevTo = fromDate;
                break;
            case THIS_YEAR:
                fromDate = today.withDayOfYear(1);
                prevFrom = fromDate.minusYears(1);
                prevTo = toDate.minusYears(1);
                break;
            case LAST_30_DAYS:
            default:
                fromDate = today.minusDays(29);
                prevFrom = fromDate.minusDays(30);
                prevTo = fromDate;
                break;
        }

        KpiResponse kpi = buildKpi(fromDate, toDate, prevFrom, prevTo);
        List<ChartPointResponse> chart = buildChart(period, fromDate, toDate);

        // Lấy dư 1 đơn để dùng chung cho bảng "đơn mới nhất" và luồng hoạt động
        List<AdminTransactionResponse> latestPaid = orderService.getLatestPaidOrders(ACTIVITY_LIMIT);
        List<AdminTransactionResponse> latestOrders = new ArrayList<>();
        for (int i = 0; i < latestPaid.size() && i < LATEST_ORDER_LIMIT; i++) {
            latestOrders.add(latestPaid.get(i));
        }

        return HomepageResponse.builder()
                .period(period)
                .fromDate(fromDate)
                .toDate(today)
                .kpi(kpi)
                .chart(chart)
                .latestOrders(latestOrders)
                .openBatches(buildOpenBatches())
                .recentActivities(buildActivities(latestPaid))
                .build();
    }

    // ===== KPI =====
    private KpiResponse buildKpi(LocalDate fromDate, LocalDate toDate, LocalDate prevFrom, LocalDate prevTo) {
        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime to = toDate.atStartOfDay();
        LocalDateTime pFrom = prevFrom.atStartOfDay();
        LocalDateTime pTo = prevTo.atStartOfDay();

        long revenue = orderService.getPaidRevenue(from, to);
        long prevRevenue = orderService.getPaidRevenue(pFrom, pTo);

        long learners = examAttemptService.countActiveLearners(from, to);
        long prevLearners = examAttemptService.countActiveLearners(pFrom, pTo);

        long newUsers = userService.countNewUsers(fromDate, toDate);
        long prevNewUsers = userService.countNewUsers(prevFrom, prevTo);

        long submitted = examAttemptService.countSubmitted(from, to);
        long prevSubmitted = examAttemptService.countSubmitted(pFrom, pTo);

        double passRate = rate(examAttemptService.countPassed(from, to), submitted);
        double prevPassRate = rate(examAttemptService.countPassed(pFrom, pTo), prevSubmitted);

        // Tỉ lệ đạt: so sánh bằng chênh lệch điểm phần trăm
        KpiMetricResponse passRateMetric = KpiMetricResponse.builder()
                .value(passRate)
                .previousValue(prevPassRate)
                .changePercent(round1(passRate - prevPassRate))
                .build();

        // Lớp đang mở là số hiện tại, không có lịch sử để so sánh
        KpiMetricResponse openBatchMetric = KpiMetricResponse.builder()
                .value(courseService.countOpenBatches())
                .build();

        return KpiResponse.builder()
                .revenue(metric(revenue, prevRevenue))
                .activeLearners(metric(learners, prevLearners))
                .newUsers(metric(newUsers, prevNewUsers))
                .submissions(metric(submitted, prevSubmitted))
                .passRate(passRateMetric)
                .openBatches(openBatchMetric)
                .build();
    }

    private KpiMetricResponse metric(long value, long previousValue) {
        Double change;
        if (previousValue == 0) {
            // Kỳ trước bằng 0: không tính được %, trả 0 nếu kỳ này cũng bằng 0
            change = value == 0 ? 0.0 : null;
        } else {
            change = round1((value - previousValue) * 100.0 / previousValue);
        }
        return KpiMetricResponse.builder()
                .value(value)
                .previousValue(previousValue)
                .changePercent(change)
                .build();
    }

    private double rate(long part, long total) {
        if (total == 0) {
            return 0.0;
        }
        return round1(part * 100.0 / total);
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    // ===== Biểu đồ doanh thu & học viên mới =====
    private List<ChartPointResponse> buildChart(HomepagePeriod period, LocalDate fromDate, LocalDate toDate) {
        Map<LocalDate, Long> revenueByDay =
                orderService.getPaidRevenueByDay(fromDate.atStartOfDay(), toDate.atStartOfDay());
        Map<LocalDate, Long> usersByDay = userService.getNewUsersByDay(fromDate, toDate);

        List<ChartPointResponse> points = new ArrayList<>();

        if (period == HomepagePeriod.THIS_YEAR) {
            // 12 điểm theo tháng, tháng chưa tới có giá trị 0
            long[] revenueByMonth = new long[12];
            long[] usersByMonth = new long[12];
            for (Map.Entry<LocalDate, Long> entry : revenueByDay.entrySet()) {
                revenueByMonth[entry.getKey().getMonthValue() - 1] += entry.getValue();
            }
            for (Map.Entry<LocalDate, Long> entry : usersByDay.entrySet()) {
                usersByMonth[entry.getKey().getMonthValue() - 1] += entry.getValue();
            }
            for (int month = 0; month < 12; month++) {
                points.add(ChartPointResponse.builder()
                        .label("T" + (month + 1))
                        .revenue(revenueByMonth[month])
                        .newStudents(usersByMonth[month])
                        .build());
            }
            return points;
        }

        // 7 hoặc 30 điểm theo ngày
        for (LocalDate day = fromDate; day.isBefore(toDate); day = day.plusDays(1)) {
            Long revenue = revenueByDay.get(day);
            Long users = usersByDay.get(day);
            points.add(ChartPointResponse.builder()
                    .label(day.format(DAY_LABEL))
                    .revenue(revenue == null ? 0L : revenue)
                    .newStudents(users == null ? 0L : users)
                    .build());
        }
        return points;
    }

    // ===== Lớp đang mở =====
    private List<OpenBatchResponse> buildOpenBatches() {
        List<CourseBatches> batches = courseService.getOpenBatches(OPEN_BATCH_LIMIT);
        List<OpenBatchResponse> result = new ArrayList<>();
        for (CourseBatches b : batches) {
            Course course = b.getCourse();
            String instructorName = course.getInstructor() == null ? null : course.getInstructor().getFullName();
            result.add(OpenBatchResponse.builder()
                    .publicId(b.getPublicId())
                    .coursePublicId(course.getPublicId())
                    .title(b.getTitle())
                    .courseTitle(course.getTitle())
                    .instructorName(instructorName)
                    .schedule(b.getSchedule())
                    .start(toLocalDate(b.getStart()))
                    .currentSize(b.getCurrentSize() == null ? 0L : b.getCurrentSize())
                    .maxSize(b.getMaxSize())
                    .build());
        }
        return result;
    }

    // ===== Hoạt động gần đây: gộp từ tài khoản mới, bài nộp, đơn hàng, bình luận =====
    private List<ActivityResponse> buildActivities(List<AdminTransactionResponse> latestPaid) {
        List<ActivityResponse> activities = new ArrayList<>();

        for (User u : userService.getLatestUsers(ACTIVITY_LIMIT)) {
            LocalDate created = toLocalDate(u.getCreatedAt());
            activities.add(ActivityResponse.builder()
                    .type("NEW_USER")
                    .actorName(u.getFullName())
                    .description("Đăng ký tài khoản mới")
                    .time(created == null ? null : created.atStartOfDay())
                    .build());
        }

        for (ExamAttempt a : examAttemptService.getLatestSubmitted(ACTIVITY_LIMIT)) {
            StringBuilder description = new StringBuilder("Nộp bài ").append(a.getExam().getTitle());
            if (a.getTotalScore() != null) {
                description.append(" - ").append(formatScore(a.getTotalScore())).append(" điểm");
            }
            if (a.getIsPassed() != null) {
                description.append(a.getIsPassed() ? " (Đạt)" : " (Chưa đạt)");
            }
            activities.add(ActivityResponse.builder()
                    .type("EXAM_SUBMITTED")
                    .actorName(a.getUser().getFullName())
                    .description(description.toString())
                    .time(a.getSubmitTime())
                    .build());
        }

        for (AdminTransactionResponse o : latestPaid) {
            activities.add(ActivityResponse.builder()
                    .type("NEW_ORDER")
                    .actorName(o.getFullName())
                    .description("Mua đề " + o.getTitle())
                    .time(o.getPaidAt())
                    .build());
        }

        for (NewsComment c : newsService.getLatestComments(ACTIVITY_LIMIT)) {
            LocalDate date = toLocalDate(c.getDate());
            activities.add(ActivityResponse.builder()
                    .type("NEW_COMMENT")
                    .actorName(c.getUser().getFullName())
                    .description("Bình luận tin \"" + c.getNews().getTitle() + "\"")
                    .time(date == null ? null : date.atStartOfDay())
                    .build());
        }

        // Mới nhất lên đầu, hoạt động không có thời gian xếp cuối
        Collections.sort(activities, new Comparator<ActivityResponse>() {
            @Override
            public int compare(ActivityResponse a, ActivityResponse b) {
                if (a.getTime() == null && b.getTime() == null) {
                    return 0;
                }
                if (a.getTime() == null) {
                    return 1;
                }
                if (b.getTime() == null) {
                    return -1;
                }
                return b.getTime().compareTo(a.getTime());
            }
        });

        List<ActivityResponse> result = new ArrayList<>();
        for (int i = 0; i < activities.size() && i < ACTIVITY_LIMIT; i++) {
            result.add(activities.get(i));
        }
        return result;
    }

    private String formatScore(Double score) {
        if (score == Math.floor(score)) {
            return String.valueOf(score.longValue());
        }
        return String.valueOf(round1(score));
    }

    // java.sql.Date không hỗ trợ toInstant() nên phải tách trường hợp
    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate();
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
