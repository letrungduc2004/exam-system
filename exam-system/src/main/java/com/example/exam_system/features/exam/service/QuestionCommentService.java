package com.example.exam_system.features.exam.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.request.QuestionCommentRequest;
import com.example.exam_system.features.exam.dto.response.QuestionCommentResponse;
import com.example.exam_system.features.exam.entity.Question;
import com.example.exam_system.features.exam.entity.QuestionComment;
import com.example.exam_system.features.exam.repository.QuestionCommentRepository;
import com.example.exam_system.features.exam.repository.QuestionRepository;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionCommentService {
    private final UserService userService;
    private final QuestionCommentRepository questionCommentRepository;
    private final QuestionRepository questionRepository;

    public List<QuestionCommentResponse> getAllCommentByQuestionId(Long questionId) {

        List<QuestionComment> question = questionCommentRepository
                .getCommentByQuestionId(questionId);
        List<QuestionCommentResponse> response = new ArrayList<>();
        for (QuestionComment questionComment : question) {
            QuestionCommentResponse commentResponse = QuestionCommentResponse.builder()
                    .fullName(questionComment.getUser().getFullName())
                    .content(questionComment.getContent())
                    .build();
            response.add(commentResponse);
        }
        return response;
    }

    public void saveQuestionComment(QuestionCommentRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByUserName(authentication.getName());
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new AppException(ErrorCode.QUESTION_NOT_FOUND));

        QuestionComment comment = QuestionComment.builder()
                .content(request.getContent())
                .user(user)
                .question(question)
                .build();
        questionCommentRepository.save(comment);
    }
}
