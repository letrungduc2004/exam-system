package features.exam.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.exam.entity.Question;
import com.example.exam_system.features.exam.repository.QuestionRepository;
import com.example.exam_system.features.exam.service.QuestionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock QuestionRepository questionRepository;
    @InjectMocks QuestionService questionService;

    @Test
    @DisplayName("Lấy câu hỏi theo id thành công")
    void getQuestion_found() {
        Question question = new Question();
        when(questionRepository.findById(100L)).thenReturn(Optional.of(question));

        assertThat(questionService.getQuestion(100L)).isSameAs(question);
    }

    @Test
    @DisplayName("Câu hỏi không tồn tại -> QUESTION_NOT_FOUND")
    void getQuestion_notFound() {
        when(questionRepository.findById(100L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.getQuestion(100L))
                .isInstanceOf(AppException.class)
                .satisfies(e -> assertThat(((AppException) e).getErrorCode()).isEqualTo(ErrorCode.QUESTION_NOT_FOUND));
    }

    @Test
    @DisplayName("Đếm số câu hỏi không thuộc phần thi: trả đúng kết quả từ repository")
    void countQuestionInvalid() {
        when(questionRepository.countQuestionInvalid(10L, List.of(100L, 999L))).thenReturn(1L);

        assertThat(questionService.countQuestionInvalid(10L, List.of(100L, 999L))).isEqualTo(1L);
    }
}
