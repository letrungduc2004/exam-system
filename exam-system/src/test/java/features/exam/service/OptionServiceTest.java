package features.exam.service;

import com.example.exam_system.features.exam.repository.OptionRepository;
import com.example.exam_system.features.exam.repository.projection.QuestionProjection;
import com.example.exam_system.features.exam.service.OptionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OptionServiceTest {

    @Mock OptionRepository optionRepository;
    @InjectMocks OptionService optionService;

    @Test
    @DisplayName("Lấy câu hỏi + đáp án theo phần thi")
    void getQuestionByPartId() {
        QuestionProjection row = mock(QuestionProjection.class);
        when(optionRepository.getQuestionByPartId(10L)).thenReturn(List.of(row));

        assertThat(optionService.getQuestionByPartId(10L)).containsExactly(row);
    }

    @Test
    @DisplayName("Lấy câu hỏi + đáp án theo bài thi")
    void getQuestionByExamId() {
        QuestionProjection row = mock(QuestionProjection.class);
        when(optionRepository.getQuestionByExamId(1L)).thenReturn(List.of(row));

        assertThat(optionService.getQuestionByExamId(1L)).containsExactly(row);
    }
}
