package com.example.exam_system.features.exam_attempt.service;

import com.example.exam_system.common.enums.AttemptStatus;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.response.ExamFieldResponse;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.service.ExamService;
import com.example.exam_system.features.exam.service.QuestionCommentService;
import com.example.exam_system.features.exam_attempt.dto.request.AnswerRequest;
import com.example.exam_system.features.exam_attempt.dto.request.AttemptStartRequest;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptStartResponse;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptSubmitResponse;
import com.example.exam_system.features.exam_attempt.entity.ExamAttempt;
import com.example.exam_system.features.exam_attempt.mapper.AttemptExamMapping;
import com.example.exam_system.features.exam_attempt.pattern.factory.ExamFactory;
import com.example.exam_system.features.exam_attempt.pattern.strategy.ExamStrategy;
import com.example.exam_system.features.exam_attempt.repository.ExamAttemptRepository;
import com.example.exam_system.features.exam_attempt.repository.StudentAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ExamAttemptService {
    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final UserService userService;
    private final ExamService examService;
    private final QuestionCommentService questionCommentService;
    private final ExamFactory examFactory;
    private final AttemptExamMapping attemptMapping;

    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_ATTEMPT_START')")
    public AttemptStartResponse startExam(AttemptStartRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // Kiểm tra danh tính User và Bài thi
        User user = userService.findByEmail(authentication.getName());
        Exam exam = examService.existingExam(request.getPublicExamId());

        // Tìm chiến lược phù hợp cho bài thi
        ExamStrategy typeStrategy = examFactory.strategyType(exam.getExamType());
        ExamAttempt attempt = typeStrategy.startExam(user, exam);
        return attemptMapping.toExamAttemptResponse(attempt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExamFieldResponse getQuestion(UUID publicAttemptId) {
        // Kiểm tra danh tính phiên thi, bài thi và User
        ExamAttempt attempt = examAttemptRepository.findByPublicId(publicAttemptId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));

        // Kiểm tra nếu bài thi không ở trạng thái STARTED thì không cho lấy câu hỏi
        validateAttemptInProgress(attempt);

        // Tìm chiến lược phù hợp cho bài thi
        ExamStrategy typeStrategy = resolveStrategy(attempt);
        ExamFieldResponse question = typeStrategy.getQuestion(attempt);
        return question;
    }

    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_ATTEMPT_SAVE')")
    public void autoSaveQuestion(UUID publicAttemptId, List<AnswerRequest> studentAnswer) {
        // Kiểm tra danh tính phiên thi, bài thi
        ExamAttempt attempt = examAttemptRepository.findByPublicId(publicAttemptId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));

        // Kiểm tra nếu bài thi không ở trạng thái STARTED thì không cho submit Question
        validateAttemptInProgress(attempt);

        // Tìm chiến lược phù hợp cho bài thi
        ExamStrategy typeStrategy = resolveStrategy(attempt);
        typeStrategy.autoSaveAnswer(attempt, studentAnswer);
    }

    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_ATTEMPT_SUBMIT')")
    public AttemptSubmitResponse submitExam(UUID publicAttemptId, List<AnswerRequest> studentAnswer) {
        // Kiểm tra danh tính phiên thi, bài thi
        ExamAttempt attempt = examAttemptRepository.findByPublicId(publicAttemptId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));

        // Kiểm tra nếu bài thi không ở trạng thái STARTED thì không cho nộp
        validateAttemptInProgress(attempt);

        // Tìm chiến lược phù hợp cho bài thi
        ExamStrategy typeStrategy = resolveStrategy(attempt);
        // Lưu các đáp án còn sót lại
        typeStrategy.autoSaveAnswer(attempt, studentAnswer);

        ExamAttempt submit = typeStrategy.submitExam(attempt);
        return attemptMapping.toAttemptSubmitResponse(submit);
    }

    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_ATTEMPT_DELETE')")
    public void deleteAttempt(UUID publicAttemptId) {
        ExamAttempt attempt = examAttemptRepository.findByPublicId(publicAttemptId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));
        studentAnswerRepository.deleteByExamAttemptId(attempt.getId());
        examAttemptRepository.delete(attempt);
    }


    private ExamStrategy resolveStrategy(ExamAttempt attempt) {
        Exam exam = examService.existingExam(attempt.getExam().getPublicId());
        return examFactory.strategyType(exam.getExamType());
    }

    private void validateAttemptInProgress(ExamAttempt attempt) {
        String status = attempt.getStatus();
        if (status != null && !status.equals(AttemptStatus.STARTED.name())) {
            throw new AppException(ErrorCode.EXAM_ATTEMPT_SUBMIT);
        }
    }

    // ===== ADMIN: Dashboard (feature homepage) =====
    @PreAuthorize("hasRole('ADMIN')")
    public long countSubmitted(LocalDateTime from, LocalDateTime to) {
        return examAttemptRepository.countSubmitted(from, to);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public long countPassed(LocalDateTime from, LocalDateTime to) {
        return examAttemptRepository.countPassed(from, to);
    }

    // Số học viên khác nhau có làm bài trong khoảng [from, to)
    @PreAuthorize("hasRole('ADMIN')")
    public long countActiveLearners(LocalDateTime from, LocalDateTime to) {
        return examAttemptRepository.countActiveLearners(from, to);
    }

    // Bài nộp gần nhất (đã kèm user và exam)
    @PreAuthorize("hasRole('ADMIN')")
    public List<ExamAttempt> getLatestSubmitted(int limit) {
        return examAttemptRepository.findLatestSubmitted(PageRequest.of(0, limit));
    }
}
