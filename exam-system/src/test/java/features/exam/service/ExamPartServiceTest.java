package features.exam.service;

import com.example.exam_system.features.exam.dto.response.PartFieldResponse;
import com.example.exam_system.features.exam.entity.ExamPart;
import com.example.exam_system.features.exam.repository.ExamPartRepository;
import com.example.exam_system.features.exam.service.ExamPartService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExamPartServiceTest {

    @Mock ExamPartRepository examPartRepository;
    @InjectMocks ExamPartService examPartService;

    @Test
    @DisplayName("Lấy phần thi của bài thi theo thứ tự orderIndex")
    void getAllPartExam_orderedByIndex() {
        ExamPart p1 = new ExamPart();
        ExamPart p2 = new ExamPart();
        when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L)).thenReturn(List.of(p1, p2));

        assertThat(examPartService.getAllPartExam(1L)).containsExactly(p1, p2);
    }

    @Test
    @DisplayName("Lấy danh sách phần thi theo id để làm bài")
    void getAllPart_byIds() {
        PartFieldResponse part = new PartFieldResponse(10L, "Từ vựng", 30);
        when(examPartRepository.getAllExamPart(List.of(10L))).thenReturn(List.of(part));

        assertThat(examPartService.getAllPart(List.of(10L))).containsExactly(part);
    }
}
