package features.learning.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.learning.dto.request.CompoundWordRequest;
import com.example.exam_system.features.learning.dto.request.GrammarRequest;
import com.example.exam_system.features.learning.dto.request.KanjiRequest;
import com.example.exam_system.features.learning.dto.request.VocabularyRequest;
import com.example.exam_system.features.learning.dto.response.CompoundWordResponse;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.dto.response.VocabularyResponse;
import com.example.exam_system.features.learning.service.LearningService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.UUID;

// Test các API học tập (ngữ pháp, Kanji, từ vựng):
// - GET /grammar, /kanji, /vocabulary: public, level mặc định N5
// - POST / PUT / DELETE: bắt buộc đăng nhập
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Kích hoạt request giả lập đến controller
public class LearningControllerTest {

    @Autowired
    private MockMvc mockMvc; // Tạo request giả lập -> API

    @Autowired
    private ObjectMapper objectMapper; // Chuyển object -> JSON

    @MockBean
    private LearningService learningService; // Giả lập kết quả service trả về

    private ResultActions sendJson(MockHttpServletRequestBuilder builder, Object body) throws Exception {
        return mockMvc.perform(builder
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(body)));
    }

    private GrammarRequest grammarRequest() {
        return GrammarRequest.builder()
                .level("N3")
                .structure("N + に対して")
                .meaning("Đối với")
                .example("先生は学生に対して親切です。")
                .build();
    }

    // ===================== GRAMMAR =====================

    @Test
    void getGrammar_withoutLoginAndLevel_defaultN5() throws Exception {
        // Endpoint public, không truyền level -> mặc định N5
        Mockito.when(learningService.getGrammar("N5")).thenReturn(List.of(GrammarResponse.builder()
                .publicGrammarId(UUID.randomUUID())
                .level("N5")
                .structure("N + です")
                .meaning("Là")
                .build()));

        mockMvc.perform(MockMvcRequestBuilders.get("/grammar"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách ngữ pháp"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].structure").value("N + です"));
        Mockito.verify(learningService).getGrammar("N5");
    }

    @Test
    void getGrammar_withLevel_passLevelToService() throws Exception {
        Mockito.when(learningService.getGrammar("N3")).thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/grammar").param("level", "N3"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("data").isEmpty());
        Mockito.verify(learningService).getGrammar("N3");
    }

    @Test
    @WithMockUser
    void createGrammar_validRequest_success() throws Exception {
        Mockito.when(learningService.createGrammar(ArgumentMatchers.any(GrammarRequest.class)))
                .thenReturn(GrammarResponse.builder().publicGrammarId(UUID.randomUUID())
                        .level("N3").structure("N + に対して").meaning("Đối với").build());

        sendJson(MockMvcRequestBuilders.post("/grammar"), grammarRequest())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Tạo ngữ pháp thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.structure").value("N + に対して"));

        // Kiểm tra dữ liệu ngữ pháp được truyền đúng xuống service
        ArgumentCaptor<GrammarRequest> captor = ArgumentCaptor.forClass(GrammarRequest.class);
        Mockito.verify(learningService).createGrammar(captor.capture());
        Assertions.assertEquals("N3", captor.getValue().getLevel());
        Assertions.assertEquals("Đối với", captor.getValue().getMeaning());
    }

    @Test
    @WithMockUser
    void createGrammar_blankStructure_badRequest() throws Exception {
        GrammarRequest request = grammarRequest();
        request.setStructure(" ");

        sendJson(MockMvcRequestBuilders.post("/grammar"), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.GRAMMAR_STRUCTURE_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(learningService);
    }

    @Test
    void createGrammar_withoutLogin_unauthorized() throws Exception {
        // Chỉ GET là public, tạo mới bắt buộc đăng nhập
        sendJson(MockMvcRequestBuilders.post("/grammar"), grammarRequest())
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        Mockito.verifyNoInteractions(learningService);
    }

    @Test
    @WithMockUser
    void updateGrammar_grammarNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(learningService.updateGrammar(ArgumentMatchers.eq(id), ArgumentMatchers.any(GrammarRequest.class)))
                .thenThrow(new AppException(ErrorCode.GRAMMAR_NOT_FOUND));

        sendJson(MockMvcRequestBuilders.put("/grammar/{publicGrammarId}", id), grammarRequest())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.GRAMMAR_NOT_FOUND.getMessage()));
    }

    @Test
    @WithMockUser
    void deleteGrammar_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(MockMvcRequestBuilders.delete("/grammar/{publicGrammarId}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Xóa ngữ pháp thành công"));
        Mockito.verify(learningService).deleteGrammar(id);
    }

    @Test
    @WithMockUser
    void deleteGrammar_invalidUuid_badRequest() throws Exception {
        // Path variable không phải UUID -> INVALID_REQUEST
        mockMvc.perform(MockMvcRequestBuilders.delete("/grammar/{publicGrammarId}", "abc"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1006));
        Mockito.verifyNoInteractions(learningService);
    }

    // ===================== KANJI =====================

    @Test
    void getKanji_withLevel_success() throws Exception {
        Mockito.when(learningService.getKanji("N4")).thenReturn(List.of(KanjiResponse.builder()
                .publicKanjiId(UUID.randomUUID())
                .level("N4")
                .kanjiCharacter("親")
                .sinoVietnamese("THÂN")
                .wordResponse(List.of(new CompoundWordResponse("両親", "Bố mẹ")))
                .build()));

        mockMvc.perform(MockMvcRequestBuilders.get("/kanji").param("level", "N4"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách Hán tự (Kanji)"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].kanjiCharacter").value("親"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].wordResponse[0].kanji").value("両親"));
    }

    @Test
    @WithMockUser
    void createKanji_validRequest_success() throws Exception {
        KanjiRequest request = KanjiRequest.builder()
                .level("N4")
                .kanjiCharacter("親")
                .sinoVietnamese("THÂN")
                .words(List.of(new CompoundWordRequest("両親", "Bố mẹ")))
                .build();
        Mockito.when(learningService.createKanji(ArgumentMatchers.any(KanjiRequest.class)))
                .thenReturn(KanjiResponse.builder().publicKanjiId(UUID.randomUUID()).kanjiCharacter("親").build());

        sendJson(MockMvcRequestBuilders.post("/kanji"), request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Tạo Hán tự (Kanji) thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.kanjiCharacter").value("親"));

        ArgumentCaptor<KanjiRequest> captor = ArgumentCaptor.forClass(KanjiRequest.class);
        Mockito.verify(learningService).createKanji(captor.capture());
        Assertions.assertEquals("両親", captor.getValue().getWords().get(0).getKanji());
    }

    @Test
    @WithMockUser
    void createKanji_invalidCompoundWord_badRequest() throws Exception {
        // @Valid lồng nhau: từ ghép thiếu kanji cũng bị chặn
        KanjiRequest request = KanjiRequest.builder()
                .level("N4")
                .kanjiCharacter("親")
                .words(List.of(new CompoundWordRequest("", "Bố mẹ")))
                .build();

        sendJson(MockMvcRequestBuilders.post("/kanji"), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.COMPOUND_WORD_KANJI_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(learningService);
    }

    @Test
    @WithMockUser
    void deleteKanji_kanjiNotFound_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.doThrow(new AppException(ErrorCode.KANJI_NOT_FOUND)).when(learningService).deleteKanji(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/kanji/{publicKanjiId}", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.KANJI_NOT_FOUND.getMessage()));
    }

    // ===================== VOCABULARY =====================

    @Test
    void getVocabulary_withoutLevel_defaultN5() throws Exception {
        Mockito.when(learningService.getVocabulary("N5")).thenReturn(List.of(VocabularyResponse.builder()
                .publicVocabularyId(UUID.randomUUID())
                .level("N5")
                .hiragana("みず")
                .kanji("水")
                .meaning("Nước")
                .build()));

        mockMvc.perform(MockMvcRequestBuilders.get("/vocabulary"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Danh sách từ vựng"))
                .andExpect(MockMvcResultMatchers.jsonPath("data[0].hiragana").value("みず"));
        Mockito.verify(learningService).getVocabulary("N5");
    }

    @Test
    @WithMockUser
    void createVocabulary_missingLevel_badRequest() throws Exception {
        VocabularyRequest request = VocabularyRequest.builder()
                .hiragana("みず")
                .meaning("Nước")
                .build();

        sendJson(MockMvcRequestBuilders.post("/vocabulary"), request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.LEARNING_LEVEL_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(learningService);
    }

    @Test
    @WithMockUser
    void updateVocabulary_validRequest_success() throws Exception {
        UUID id = UUID.randomUUID();
        VocabularyRequest request = VocabularyRequest.builder()
                .level("N5")
                .hiragana("みず")
                .kanji("水")
                .meaning("Nước uống")
                .build();
        Mockito.when(learningService.updateVocabulary(ArgumentMatchers.eq(id), ArgumentMatchers.any(VocabularyRequest.class)))
                .thenReturn(VocabularyResponse.builder().publicVocabularyId(id).meaning("Nước uống").build());

        sendJson(MockMvcRequestBuilders.put("/vocabulary/{publicVocabularyId}", id), request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Cập nhật từ vựng thành công"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.publicVocabularyId").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.meaning").value("Nước uống"));
    }
}
