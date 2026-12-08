package features.learning.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.learning.dto.request.CompoundWordRequest;
import com.example.exam_system.features.learning.dto.request.GrammarRequest;
import com.example.exam_system.features.learning.dto.request.KanjiRequest;
import com.example.exam_system.features.learning.dto.request.VocabularyRequest;
import com.example.exam_system.features.learning.dto.response.GrammarResponse;
import com.example.exam_system.features.learning.dto.response.KanjiResponse;
import com.example.exam_system.features.learning.entity.CompoundWord;
import com.example.exam_system.features.learning.entity.Grammar;
import com.example.exam_system.features.learning.entity.Kanji;
import com.example.exam_system.features.learning.mapper.CompoundWordMapper;
import com.example.exam_system.features.learning.mapper.GrammarMapper;
import com.example.exam_system.features.learning.mapper.KanjiMapper;
import com.example.exam_system.features.learning.mapper.VocabularyMapper;
import com.example.exam_system.features.learning.repository.GrammarRepository;
import com.example.exam_system.features.learning.repository.KanjiRepository;
import com.example.exam_system.features.learning.repository.VocabularyRepository;
import com.example.exam_system.features.learning.service.LearningService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LearningServiceTest {

    @Mock GrammarRepository grammarRepository;
    @Mock KanjiRepository kanjiRepository;
    @Mock VocabularyRepository vocabularyRepository;
    @Mock GrammarMapper grammarMapper;
    @Mock KanjiMapper kanjiMapper;
    @Mock VocabularyMapper vocabularyMapper;
    @Mock CompoundWordMapper compoundWordMapper;

    @InjectMocks LearningService learningService;

    private final UUID publicId = UUID.randomUUID();

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    private KanjiRequest kanjiRequest(List<CompoundWordRequest> words) {
        return KanjiRequest.builder().level("N3").kanjiCharacter("親").sinoVietnamese("THÂN").words(words).build();
    }

    @Nested
    @DisplayName("Ngữ pháp")
    class GrammarTests {
        @Test
        @DisplayName("Lấy theo level: map từng phần tử sang response, giữ nguyên thứ tự")
        void getGrammar_mapsAll() {
            Grammar g1 = new Grammar();
            Grammar g2 = new Grammar();
            GrammarResponse r1 = new GrammarResponse();
            GrammarResponse r2 = new GrammarResponse();
            when(grammarRepository.findByLevel("N3")).thenReturn(List.of(g1, g2));
            when(grammarMapper.toGrammarResponse(g1)).thenReturn(r1);
            when(grammarMapper.toGrammarResponse(g2)).thenReturn(r2);

            assertThat(learningService.getGrammar("N3")).containsExactly(r1, r2);
        }

        @Test
        @DisplayName("Cập nhật: map dữ liệu mới vào entity cũ rồi lưu")
        void updateGrammar_success() {
            Grammar grammar = new Grammar();
            GrammarRequest req = new GrammarRequest();
            when(grammarRepository.findByPublicId(publicId)).thenReturn(Optional.of(grammar));
            when(grammarRepository.save(grammar)).thenReturn(grammar);

            learningService.updateGrammar(publicId, req);

            verify(grammarMapper).toUpdateGrammar(grammar, req);
            verify(grammarRepository).save(grammar);
        }

        @Test
        @DisplayName("Cập nhật ngữ pháp không tồn tại -> GRAMMAR_NOT_FOUND, không lưu")
        void updateGrammar_notFound() {
            when(grammarRepository.findByPublicId(publicId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> learningService.updateGrammar(publicId, new GrammarRequest()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.GRAMMAR_NOT_FOUND));
            verify(grammarRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Kanji")
    class KanjiTests {
        @Test
        @DisplayName("Tạo kanji: các từ ghép được gắn rootKanji và thêm vào danh sách trước khi lưu")
        void createKanji_attachesCompoundWords() {
            Kanji kanji = new Kanji();
            KanjiRequest req = kanjiRequest(List.of(
                    new CompoundWordRequest("両親", "Bố mẹ"), new CompoundWordRequest("親友", "Bạn thân")));
            KanjiResponse response = new KanjiResponse();
            when(kanjiMapper.toKanji(req)).thenReturn(kanji);
            when(compoundWordMapper.toCompoundWord(any())).thenAnswer(inv -> new CompoundWord());
            when(kanjiRepository.save(kanji)).thenReturn(kanji);
            when(kanjiMapper.toKanjiResponse(kanji)).thenReturn(response);

            assertThat(learningService.createKanji(req)).isSameAs(response);
            assertThat(kanji.getWords()).hasSize(2)
                    .allSatisfy(w -> assertThat(w.getRootKanji()).isSameAs(kanji));
        }

        @Test
        @DisplayName("Tạo kanji không có từ ghép (words = null) -> vẫn lưu bình thường")
        void createKanji_nullWords() {
            Kanji kanji = new Kanji();
            KanjiRequest req = kanjiRequest(null);
            when(kanjiMapper.toKanji(req)).thenReturn(kanji);
            when(kanjiRepository.save(kanji)).thenReturn(kanji);

            learningService.createKanji(req);

            assertThat(kanji.getWords()).isEmpty();
            verifyNoInteractions(compoundWordMapper);
        }

        @Test
        @DisplayName("Cập nhật kanji: thay toàn bộ từ ghép cũ bằng danh sách mới")
        void updateKanji_replacesWords() {
            Kanji kanji = new Kanji();
            CompoundWord old = new CompoundWord();
            old.setKanji("旧");
            kanji.getWords().add(old);
            CompoundWord fresh = new CompoundWord();
            KanjiRequest req = kanjiRequest(List.of(new CompoundWordRequest("両親", "Bố mẹ")));
            when(kanjiRepository.findByPublicId(publicId)).thenReturn(Optional.of(kanji));
            when(compoundWordMapper.toCompoundWord(any())).thenReturn(fresh);
            when(kanjiRepository.save(kanji)).thenReturn(kanji);

            learningService.updateKanji(publicId, req);

            verify(kanjiMapper).toUpdateKanji(kanji, req);
            assertThat(kanji.getWords()).containsExactly(fresh);
            assertThat(fresh.getRootKanji()).isSameAs(kanji);
        }

        @Test
        @DisplayName("Xóa kanji: xóa từ ghép đi kèm rồi xóa kanji")
        void deleteKanji_clearsWords() {
            Kanji kanji = new Kanji();
            kanji.getWords().add(new CompoundWord());
            when(kanjiRepository.findByPublicId(publicId)).thenReturn(Optional.of(kanji));

            learningService.deleteKanji(publicId);

            assertThat(kanji.getWords()).isEmpty();
            verify(kanjiRepository).delete(kanji);
        }

        @Test
        @DisplayName("Xóa kanji không tồn tại -> KANJI_NOT_FOUND")
        void deleteKanji_notFound() {
            when(kanjiRepository.findByPublicId(publicId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> learningService.deleteKanji(publicId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.KANJI_NOT_FOUND));
            verify(kanjiRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("Từ vựng")
    class VocabularyTests {
        @Test
        @DisplayName("Cập nhật từ vựng không tồn tại -> VOCABULARY_NOT_FOUND")
        void updateVocabulary_notFound() {
            when(vocabularyRepository.findByPublicId(publicId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> learningService.updateVocabulary(publicId, new VocabularyRequest()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.VOCABULARY_NOT_FOUND));
            verifyNoInteractions(vocabularyMapper);
        }
    }
}
