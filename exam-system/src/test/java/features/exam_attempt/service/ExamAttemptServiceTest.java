package features.exam_attempt.service;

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
import com.example.exam_system.features.exam_attempt.service.ExamAttemptService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamAttemptServiceTest {

    @Mock ExamAttemptRepository examAttemptRepository;
    @Mock StudentAnswerRepository studentAnswerRepository;
    @Mock UserService userService;
    @Mock ExamService examService;
    @Mock QuestionCommentService questionCommentService;
    @Mock ExamFactory examFactory;
    @Mock AttemptExamMapping attemptMapping;
    @Mock ExamStrategy strategy;

    @InjectMocks ExamAttemptService examAttemptService;

    private final UUID attemptId = UUID.randomUUID();
    private final UUID examId = UUID.randomUUID();
    private Exam exam;

    @BeforeEach
    void setUp() {
        exam = new Exam();
        exam.setPublicId(examId);
        exam.setExamType("BJT");
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    private ExamAttempt attempt(String status) {
        return ExamAttempt.builder().id(7L).publicId(attemptId).exam(exam).status(status).build();
    }

    // Bài thi BJT -> factory trả về strategy tương ứng
    private void stubStrategy() {
        when(examService.existingExam(examId)).thenReturn(exam);
        when(examFactory.strategyType("BJT")).thenReturn(strategy);
    }

    @Test
    @DisplayName("Bắt đầu làm bài: chọn strategy theo loại đề và trả về thông tin phiên")
    void startExam() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("a@gmail.com", null, List.of()));
        User user = new User();
        ExamAttempt created = attempt("STARTED");
        AttemptStartResponse response = new AttemptStartResponse();
        when(userService.findByEmail("a@gmail.com")).thenReturn(user);
        stubStrategy();
        when(strategy.startExam(user, exam)).thenReturn(created);
        when(attemptMapping.toExamAttemptResponse(created)).thenReturn(response);

        assertThat(examAttemptService.startExam(AttemptStartRequest.builder().publicExamId(examId).build()))
                .isSameAs(response);
    }

    @Nested
    @DisplayName("Lấy câu hỏi / lưu tạm đáp án")
    class InProgress {
        @Test
        @DisplayName("Phiên làm bài không tồn tại -> EXAM_ATTEMPT_NOT_FOUND")
        void notFound() {
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> examAttemptService.getQuestion(attemptId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));
        }

        @Test
        @DisplayName("Bài đã nộp thì không được lấy câu hỏi -> EXAM_ATTEMPT_SUBMIT")
        void getQuestion_alreadySubmitted() {
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt("SUBMITTED")));

            assertThatThrownBy(() -> examAttemptService.getQuestion(attemptId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_SUBMIT));
            verifyNoInteractions(examFactory);
        }

        @Test
        @DisplayName("Đang làm bài: lấy câu hỏi qua strategy của loại đề")
        void getQuestion_success() {
            ExamAttempt attempt = attempt("STARTED");
            ExamFieldResponse fields = new ExamFieldResponse(examId, "BJT 01", "BJT", 100, null);
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt));
            stubStrategy();
            when(strategy.getQuestion(attempt)).thenReturn(fields);

            assertThat(examAttemptService.getQuestion(attemptId)).isSameAs(fields);
        }

        @Test
        @DisplayName("Lưu tạm khi bài đã nộp -> EXAM_ATTEMPT_SUBMIT, không lưu đáp án")
        void autoSave_alreadySubmitted() {
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt("SUBMITTED")));

            assertThatThrownBy(() -> examAttemptService.autoSaveQuestion(attemptId, List.of(new AnswerRequest())))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_SUBMIT));
            verify(strategy, never()).autoSaveAnswer(any(), any());
        }

        @Test
        @DisplayName("Lưu tạm thành công: chuyển đáp án cho strategy")
        void autoSave_success() {
            ExamAttempt attempt = attempt("STARTED");
            List<AnswerRequest> answers = List.of(new AnswerRequest());
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt));
            stubStrategy();

            examAttemptService.autoSaveQuestion(attemptId, answers);

            verify(strategy).autoSaveAnswer(attempt, answers);
        }
    }

    @Nested
    @DisplayName("Nộp bài")
    class Submit {
        @Test
        @DisplayName("Thành công: lưu các đáp án còn sót TRƯỚC rồi mới chấm điểm")
        void success_savesThenSubmits() {
            ExamAttempt attempt = attempt("STARTED");
            ExamAttempt submitted = attempt("SUBMITTED");
            List<AnswerRequest> answers = List.of(new AnswerRequest());
            AttemptSubmitResponse response = new AttemptSubmitResponse();
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt));
            stubStrategy();
            when(strategy.submitExam(attempt)).thenReturn(submitted);
            when(attemptMapping.toAttemptSubmitResponse(submitted)).thenReturn(response);

            assertThat(examAttemptService.submitExam(attemptId, answers)).isSameAs(response);

            InOrder inOrder = inOrder(strategy);
            inOrder.verify(strategy).autoSaveAnswer(attempt, answers);
            inOrder.verify(strategy).submitExam(attempt);
        }

        @Test
        @DisplayName("Nộp lại bài đã nộp -> EXAM_ATTEMPT_SUBMIT, không chấm điểm lại")
        void alreadySubmitted() {
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt("SUBMITTED")));

            assertThatThrownBy(() -> examAttemptService.submitExam(attemptId, List.of()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_SUBMIT));
            verify(strategy, never()).submitExam(any());
        }

        @Test
        @DisplayName("Loại đề không có strategy -> EXAM_TYPE_STRATEGY")
        void unsupportedType() {
            when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt("STARTED")));
            when(examService.existingExam(examId)).thenReturn(exam);
            when(examFactory.strategyType("BJT")).thenThrow(new AppException(ErrorCode.EXAM_TYPE_STRATEGY));

            assertThatThrownBy(() -> examAttemptService.submitExam(attemptId, List.of()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_TYPE_STRATEGY));
        }
    }

    @Test
    @DisplayName("Xóa phiên làm bài: xóa đáp án của học viên trước, rồi xóa phiên")
    void deleteAttempt() {
        ExamAttempt attempt = attempt("SUBMITTED");
        when(examAttemptRepository.findByPublicId(attemptId)).thenReturn(Optional.of(attempt));

        examAttemptService.deleteAttempt(attemptId);

        InOrder inOrder = inOrder(studentAnswerRepository, examAttemptRepository);
        inOrder.verify(studentAnswerRepository).deleteByExamAttemptId(7L);
        inOrder.verify(examAttemptRepository).delete(attempt);
    }

    @Test
    @DisplayName("Bài nộp gần nhất: giới hạn số bản ghi bằng PageRequest(0, limit)")
    void latestSubmitted() {
        List<ExamAttempt> latest = List.of(attempt("SUBMITTED"));
        when(examAttemptRepository.findLatestSubmitted(PageRequest.of(0, 5))).thenReturn(latest);

        assertThat(examAttemptService.getLatestSubmitted(5)).isSameAs(latest);
    }
}
