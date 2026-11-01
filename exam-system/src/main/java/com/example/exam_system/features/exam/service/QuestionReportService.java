package com.example.exam_system.features.exam.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.request.QuestionCommentRequest;
import com.example.exam_system.features.exam.entity.Question;
import com.example.exam_system.features.exam.entity.QuestionReport;
import com.example.exam_system.features.exam.repository.QuestionCommentRepository;
import com.example.exam_system.features.exam.repository.QuestionReportRepository;
import com.example.exam_system.features.exam.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuestionReportService {
    private final QuestionReportRepository questionReportRepository;
    private final UserService userService;
    private final QuestionRepository questionRepository;


    public void createReportQuestion(QuestionCommentRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByUserName(authentication.getName());
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new AppException(ErrorCode.QUESTION_NOT_FOUND));
        try {
            QuestionReport questionReport = new QuestionReport();
            questionReport.setContent(request.getContent());
            questionReport.setUser(user);
            questionReport.setQuestion(question);
            questionReportRepository.save(questionReport);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.QUESTION_REPORT_DUPLICATED);
        }
    }
}
