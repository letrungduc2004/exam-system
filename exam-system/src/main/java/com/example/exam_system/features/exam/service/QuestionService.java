package com.example.exam_system.features.exam.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.exam.dto.response.QuestionFieldResponse;
import com.example.exam_system.features.exam.entity.Question;
import com.example.exam_system.features.exam.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;

    public Question getQuestion(Long questionId) {
//        Question question = questionRepository.getQuestionById(questionId).orElseThrow(()
//                -> new AppException(ErrorCode.QUESTION_NOT_FOUND));
        Question question = questionRepository.findById(questionId).orElseThrow(()
                -> new AppException(ErrorCode.QUESTION_NOT_FOUND));
        return question;
    }

    public Long countQuestionInvalid(Long partId, List<Long> questionId) {
        return questionRepository.countQuestionInvalid(partId, questionId);
    }

    public Question getReferenceQuestion(Long questionId) {
        return questionRepository.getReferenceById(questionId);
    }
}
