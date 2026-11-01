package com.example.exam_system.features.exam_attempt.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.request.QuestionCommentRequest;
import com.example.exam_system.features.exam.dto.response.ExamHistoryResponse;
import com.example.exam_system.features.exam.dto.response.PartHistoryResponse;
import com.example.exam_system.features.exam.dto.response.QuestionCommentResponse;
import com.example.exam_system.features.exam.dto.response.QuestionHistoryResponse;
import com.example.exam_system.features.exam.entity.Option;
import com.example.exam_system.features.exam.entity.Question;
import com.example.exam_system.features.exam.entity.QuestionComment;
import com.example.exam_system.features.exam.service.ExamService;
import com.example.exam_system.features.exam.service.QuestionCommentService;
import com.example.exam_system.features.exam.service.QuestionReportService;
import com.example.exam_system.features.exam.service.QuestionService;
import com.example.exam_system.features.exam_attempt.dto.request.AIChatRequest;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptDetailResponse;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptHistoryResponse;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptQuestionDetailResponse;
import com.example.exam_system.features.exam_attempt.entity.ExamAttempt;
import com.example.exam_system.features.exam_attempt.entity.StudentAnswer;
import com.example.exam_system.features.exam_attempt.mapper.AttemptExamMapping;
import com.example.exam_system.features.exam_attempt.mapper.AttemptHistoryMapping;
import com.example.exam_system.features.exam_attempt.repository.ExamAttemptRepository;
import com.example.exam_system.features.exam_attempt.repository.StudentAnswerRepository;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttemptHistoryService {

    private final ExamService examService;
    private final UserService userService;
    private final QuestionCommentService questionCommentService;
    private final QuestionService questionService;
    private final QuestionReportService questionReportService;
    private final AttemptHistoryMapping historyMapping;
    private final AttemptExamMapping attemptExamMapping;
    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAnswerRepository studentAnswerRepository;

//    @Value("spring.ai.openai.api-key")
//    @NonFinal
//    private final String AI_KEY;

    private final ChatClient chatClient;

    @Transactional(rollbackFor = Exception.class)
    public Page<AttemptHistoryResponse> getAttemptHistory(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        User user = userService.findByUserName(authentication.getName());
        Page<ExamAttempt> attempt = examAttemptRepository.findByUserId(user.getId(), pageable);
        List<AttemptHistoryResponse> result = historyMapping.toAttemptListHistory(attempt.getContent());
        return new PageImpl<>(result, attempt.getPageable(), attempt.getTotalElements());
    }

    @Transactional(readOnly = true)
    public AttemptDetailResponse getDetailAttemptHistory(UUID attemptPublicId) {
        // 1. Lấy thông tin phiên làm bài
        ExamAttempt attempt = examAttemptRepository.findByPublicId(attemptPublicId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));

        // 2. Lấy thông tin chi tiết bài thi từ ExamService
        ExamHistoryResponse examHistory = examService.getExamHistoryInformation(attempt.getExam().getPublicId());

        // 3. Lấy câu trả lời của học sinh
        List<StudentAnswer> questionAnswer = studentAnswerRepository.getAllQuestionBJT(attempt.getId());
        Map<Long, Long> mappingQuestion = questionAnswer.stream().collect(Collectors.toMap(
                x -> x.getQuestion().getId(),
                x -> x.getSelectedOption().getId()
        ));

        // Mapping câu trả lời sinh viên vào bài thi
        for (PartHistoryResponse part : examHistory.getPart()) {
            List<QuestionHistoryResponse> result = new ArrayList<>();
            for (QuestionHistoryResponse q : part.getQuestion()) {
                AttemptQuestionDetailResponse response = AttemptQuestionDetailResponse.builder()
                        .questionId(q.getQuestionId())
                        .questionContent(q.getQuestionContent())
                        .explaining(q.getExplaining())
                        .optionList(q.getOptionList())
                        .idOptionChoice(mappingQuestion.get(q.getQuestionId()))
                        .partId(q.getPartId())
                        .build();
                result.add(response);
            }
            // set lại mảng result này cho đối tượng part để update idOptionChoice
            part.setQuestion(result);
        }

        return AttemptDetailResponse.builder()
                .publicAttemptId(attempt.getPublicId())
                .submitTime(attempt.getSubmitTime())
                .totalTime(historyMapping.definedSubmitTime(attempt))
                .totalScore(historyMapping.definedTotalScore(attempt))
                .correctAnswersCount(attemptExamMapping.definedCorrectCount(attempt))
                .isPassed(attempt.getIsPassed())
                .message(attempt.getMessage())

                .publicExamId(examHistory.getPublicExamId())
                .title(examHistory.getTitle())
                .examType(examHistory.getExamType())
                .level(examHistory.getLevel())
                .part(examHistory.getPart())
                .build();
    }

    // Ai Chat Model
    @Transactional
    public String AIChatClient(AIChatRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByUserName(authentication.getName());
        Question question = questionService.getQuestion(request.getQuestionId());
        List<String> optionName = question.getOptions().stream()
                .map(x -> x.getContent())
                .collect(Collectors.toList());

        String rulePrompt = """
                1. Hãy trả lời một cách ngắn gọn, dễ hiểu nhất có thể  
                2. Bạn chỉ được phép trả lời các câu hỏi liên quan trực tiếp đến câu hỏi tiếng Nhật trên (ví dụ: giải thích ngữ pháp, từ vựng, tại sao chọn đáp án đó, dịch nghĩa, phân tích cấu trúc câu).
                3. Nếu người dùng hỏi câu hỏi ngoài lề hoặc không liên quan đến câu hỏi ôn tập này (ví dụ: hỏi về lập trình, toán học, thời tiết, viết code, tán gẫu ngoài lề, hoặc các chủ đề tiếng Nhật khác không liên quan), bạn phải từ chối một cách lịch sự và hướng dẫn họ tập trung vào câu hỏi hiện tại.
                   Ví dụ phản hồi từ chối: "Xin lỗi, tôi chỉ có thể hỗ trợ giải thích câu hỏi tiếng Nhật này. Bạn có thắc mắc gì về ngữ pháp hay từ vựng của câu này không?"
                4. Khi trình bày câu trả lời, KHÔNG sử dụng ký tự đặc biệt như *, **, #, hoặc các ký hiệu trang trí. Chỉ dùng văn bản thuần túy, trình bày rõ ràng, dễ hiểu.
                """;

        String systemPrompt = String.format("""
                Bạn là một trợ lý ảo hỗ trợ học tiếng Nhật chuyên nghiệp và thân thiện.
                Mục tiêu duy nhất của bạn là giải thích ngắn gọn câu hỏi ôn tập dưới đây cho người dùng.
                Thông tin câu hỏi hiện tại:
                - Nội dung câu hỏi: %s
                - Các lựa chọn đáp án: %s
                - Ràng buộc đầu ra dữ liệu: %s
                """, question.getContent(), optionName, rulePrompt);

        SystemMessage promptSystem = new SystemMessage(systemPrompt);
        UserMessage promptUser = new UserMessage(request.getRequest());
        Prompt prompt = new Prompt(promptSystem, promptUser);
        String aiResponse = chatClient
                .prompt(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, user.getId()))
                .call()
                .content();
        // Sau khi lấy kết quả xong thì Spring AI lưu đồng thời
        // Câu hỏi + response AI vào DB làm context memory
        return aiResponse;
    }

    // Comment
    @Transactional
    public List<QuestionCommentResponse> getAllComment(Long questionId) {
        List<QuestionCommentResponse> questionComments = questionCommentService
                .getAllCommentByQuestionId(questionId);
        return questionComments;
    }

    public void saveQuestionComment(QuestionCommentRequest request) {
        questionCommentService.saveQuestionComment(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createReportQuestion(QuestionCommentRequest request) {
        questionReportService.createReportQuestion(request);
    }
}
