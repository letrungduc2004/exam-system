package features.exam_attempt.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.response.ExamHistoryResponse;
import com.example.exam_system.features.exam.dto.response.PartHistoryResponse;
import com.example.exam_system.features.exam.dto.response.QuestionHistoryResponse;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.entity.Option;
import com.example.exam_system.features.exam.entity.Question;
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
import com.example.exam_system.features.exam_attempt.service.AttemptHistoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttemptHistoryServiceTest {

    @Mock ExamService examService;
    @Mock UserService userService;
    @Mock QuestionCommentService questionCommentService;
    @Mock QuestionService questionService;
    @Mock QuestionReportService questionReportService;
    @Mock AttemptHistoryMapping historyMapping;
    @Mock AttemptExamMapping attemptExamMapping;
    @Mock ExamAttemptRepository examAttemptRepository;
    @Mock StudentAnswerRepository studentAnswerRepository;
    // Chuỗi fluent API của ChatClient -> dùng deep stubs
    @Mock(answer = Answers.RETURNS_DEEP_STUBS) ChatClient chatClient;

    @InjectMocks AttemptHistoryService attemptHistoryService;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void login() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("a@gmail.com", null, List.of()));
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    @Nested
    @DisplayName("Lịch sử làm bài")
    class History {
        @Test
        @DisplayName("Lấy lịch sử theo người dùng đang đăng nhập, giữ nguyên phân trang")
        void listByCurrentUser() {
            Pageable pageable = PageRequest.of(0, 5);
            List<ExamAttempt> attempts = List.of(new ExamAttempt());
            when(userService.findByEmail("a@gmail.com")).thenReturn(User.builder().id(userId).build());
            when(examAttemptRepository.findByUserId(userId, pageable)).thenReturn(new PageImpl<>(attempts, pageable, 12));
            when(historyMapping.toAttemptListHistory(attempts)).thenReturn(List.of(new AttemptHistoryResponse()));

            Page<AttemptHistoryResponse> result = attemptHistoryService.getAttemptHistory(pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(12);
            assertThat(result.getPageable()).isEqualTo(pageable);
        }

        @Test
        @DisplayName("Chi tiết: phiên làm bài không tồn tại -> EXAM_ATTEMPT_NOT_FOUND")
        void detail_notFound() {
            UUID attemptId = UUID.randomUUID();
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> attemptHistoryService.getDetailAttemptHistory(attemptId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));
            verifyNoInteractions(examService, studentAnswerRepository);
        }

        @Test
        @DisplayName("Chi tiết: gắn đáp án học viên đã chọn vào từng câu, câu bỏ trống có idOptionChoice = null")
        void detail_mapsStudentChoice() {
            UUID attemptId = UUID.randomUUID();
            UUID examId = UUID.randomUUID();
            Exam exam = new Exam();
            exam.setPublicId(examId);
            ExamAttempt attempt = ExamAttempt.builder().id(7L).publicId(attemptId).exam(exam)
                    .isPassed(true).message("Đạt").build();

            QuestionHistoryResponse q1 = QuestionHistoryResponse.builder().questionId(100L).questionContent("Câu 1").partId(10L).build();
            QuestionHistoryResponse q2 = QuestionHistoryResponse.builder().questionId(101L).questionContent("Câu 2").partId(10L).build();
            PartHistoryResponse part = PartHistoryResponse.builder().partId(10L).question(new ArrayList<>(List.of(q1, q2))).build();
            ExamHistoryResponse history = ExamHistoryResponse.builder().publicExamId(examId).title("BJT 01")
                    .examType("BJT").part(List.of(part)).build();

            Question question = new Question();
            question.setId(100L);
            Option option = new Option();
            option.setId(1001L);
            StudentAnswer answer = StudentAnswer.builder().question(question).selectedOption(option).build();

            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt));
            when(examService.getExamHistoryInformation(examId)).thenReturn(history);
            when(studentAnswerRepository.getAllQuestionBJT(7L)).thenReturn(List.of(answer));
            when(historyMapping.definedSubmitTime(attempt)).thenReturn("30 phút");
            when(historyMapping.definedTotalScore(attempt)).thenReturn("600/800");
            when(attemptExamMapping.definedCorrectCount(attempt)).thenReturn("1/2");

            AttemptDetailResponse result = attemptHistoryService.getDetailAttemptHistory(attemptId);

            assertThat(result.getPublicAttemptId()).isEqualTo(attemptId);
            assertThat(result.getTitle()).isEqualTo("BJT 01");
            assertThat(result.getTotalScore()).isEqualTo("600/800");
            assertThat(result.getCorrectAnswersCount()).isEqualTo("1/2");
            assertThat(result.getIsPassed()).isTrue();
            List<QuestionHistoryResponse> questions = result.getPart().get(0).getQuestion();
            assertThat(questions).hasSize(2).allSatisfy(q -> assertThat(q).isInstanceOf(AttemptQuestionDetailResponse.class));
            assertThat(((AttemptQuestionDetailResponse) questions.get(0)).getIdOptionChoice()).isEqualTo(1001L);
            assertThat(((AttemptQuestionDetailResponse) questions.get(0)).getQuestionContent()).isEqualTo("Câu 1");
            assertThat(((AttemptQuestionDetailResponse) questions.get(1)).getIdOptionChoice()).isNull();
        }
    }

    @Nested
    @DisplayName("Hỏi AI về câu hỏi")
    class AIChat {
        @Test
        @DisplayName("Đưa nội dung câu hỏi + đáp án vào system prompt và trả về câu trả lời của AI")
        @SuppressWarnings("unchecked")
        void buildsPromptAndReturnsContent() {
            Question question = new Question();
            question.setContent("日本語の質問");
            Option a = new Option();
            a.setContent("答えA");
            Option b = new Option();
            b.setContent("答えB");
            question.setOptions(List.of(a, b));
            when(userService.findByEmail("a@gmail.com")).thenReturn(User.builder().id(userId).build());
            when(questionService.getQuestion(100L)).thenReturn(question);
            when(chatClient.prompt(any(Prompt.class)).advisors(any(Consumer.class)).call().content())
                    .thenReturn("Giải thích ngữ pháp");

            String result = attemptHistoryService.AIChatClient(
                    AIChatRequest.builder().questionId(100L).request("Vì sao chọn A?").build());

            assertThat(result).isEqualTo("Giải thích ngữ pháp");
            ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
            verify(chatClient, atLeastOnce()).prompt(captor.capture());
            Prompt prompt = captor.getValue();
            assertThat(prompt.getInstructions().get(0).getText())
                    .contains("日本語の質問").contains("答えA").contains("答えB");
            assertThat(prompt.getInstructions().get(1).getText()).isEqualTo("Vì sao chọn A?");
        }

        @Test
        @DisplayName("Câu hỏi không tồn tại -> lỗi QUESTION_NOT_FOUND, không gọi AI")
        void questionNotFound() {
            when(userService.findByEmail("a@gmail.com")).thenReturn(User.builder().id(userId).build());
            when(questionService.getQuestion(100L)).thenThrow(new AppException(ErrorCode.QUESTION_NOT_FOUND));

            assertThatThrownBy(() -> attemptHistoryService.AIChatClient(
                    AIChatRequest.builder().questionId(100L).request("?").build()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_NOT_FOUND));
            verifyNoInteractions(chatClient);
        }
    }
}
