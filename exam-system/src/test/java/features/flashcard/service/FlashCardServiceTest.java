package features.flashcard.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.response.OptionFieldResponse;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.entity.ExamPart;
import com.example.exam_system.features.exam.entity.Explanation;
import com.example.exam_system.features.exam.entity.Option;
import com.example.exam_system.features.exam.entity.Question;
import com.example.exam_system.features.exam.repository.ExplanationRepository;
import com.example.exam_system.features.exam.repository.OptionRepository;
import com.example.exam_system.features.exam.repository.QuestionRepository;
import com.example.exam_system.features.exam_attempt.entity.ExamAttempt;
import com.example.exam_system.features.exam_attempt.entity.StudentAnswer;
import com.example.exam_system.features.exam_attempt.repository.ExamAttemptRepository;
import com.example.exam_system.features.exam_attempt.repository.StudentAnswerRepository;
import com.example.exam_system.features.flashcard.dto.request.*;
import com.example.exam_system.features.flashcard.dto.response.*;
import com.example.exam_system.features.flashcard.entity.CardItem;
import com.example.exam_system.features.flashcard.entity.CardQuestion;
import com.example.exam_system.features.flashcard.entity.CardSet;
import com.example.exam_system.features.flashcard.mapper.CardItemMapping;
import com.example.exam_system.features.flashcard.mapper.CardSetMapping;
import com.example.exam_system.features.flashcard.repository.CardItemRepository;
import com.example.exam_system.features.flashcard.repository.CardQuestionRepository;
import com.example.exam_system.features.flashcard.repository.CardSetRepository;
import com.example.exam_system.features.flashcard.service.FlashCardService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlashCardServiceTest {

    @Mock CardSetRepository cardSetRepository;
    @Mock CardItemRepository cardItemRepository;
    @Mock UserService userService;
    @Mock AuthenticationService authenticationService;
    @Mock CardSetMapping cardSetMapping;
    @Mock CardItemMapping cardItemMapping;
    @Mock CardQuestionRepository cardQuestionRepository;
    @Mock QuestionRepository questionRepository;
    @Mock ExamAttemptRepository examAttemptRepository;
    @Mock StudentAnswerRepository studentAnswerRepository;
    @Mock OptionRepository optionRepository;
    @Mock ExplanationRepository explanationRepository;

    @InjectMocks FlashCardService flashCardService;

    private static final String EMAIL = "a@gmail.com";
    private final User user = User.builder().id(UUID.randomUUID()).email(EMAIL).build();
    private final UUID setPublicId = UUID.randomUUID();
    private final UUID attemptPublicId = UUID.randomUUID();

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    // Đăng nhập giả lập và trả về user hiện tại
    private void login() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(EMAIL, null, List.of()));
        when(userService.findByEmail(EMAIL)).thenReturn(user);
    }

    private CardSet cardSet(Long id, String kind, String type) {
        CardSet cs = new CardSet();
        cs.setId(id);
        cs.setPublicId(setPublicId);
        cs.setName("Bộ N3");
        cs.setKind(kind);
        cs.setType(type);
        cs.setUser(user);
        return cs;
    }

    // Bộ thẻ thuộc về user hiện tại (countCardSet = 0 nghĩa là hợp lệ)
    private CardSet ownedSet(String kind) {
        CardSet cs = cardSet(10L, kind, "ca_nhan");
        when(cardSetRepository.findByPublicId(setPublicId)).thenReturn(Optional.of(cs));
        when(cardSetRepository.countCardSet(user.getId(), 10L)).thenReturn(0L);
        return cs;
    }

    private Option option(Long id, boolean correct) {
        Option o = new Option();
        o.setId(id);
        o.setIsCorrect(correct);
        return o;
    }

    private Question question(Long id, Long examId) {
        Exam exam = new Exam();
        exam.setId(examId);
        exam.setTitle("Đề BJT 01");
        ExamPart part = new ExamPart();
        part.setName("Phần 1");
        part.setExam(exam);
        Question q = new Question();
        q.setId(id);
        q.setContent("Câu " + id);
        q.setExamPart(part);
        return q;
    }

    private ExamAttempt submittedAttempt(Long examId) {
        Exam exam = new Exam();
        exam.setId(examId);
        return ExamAttempt.builder().id(99L).publicId(attemptPublicId)
                .status("SUBMITTED").exam(exam).user(user).build();
    }

    private CardQuestion cardQuestion(Question q, CardSet cs, Boolean mastered, Boolean lastResult) {
        CardQuestion cq = new CardQuestion();
        cq.setPublicId(UUID.randomUUID());
        cq.setQuestion(q);
        cq.setCardSet(cs);
        cq.setMastered(mastered);
        cq.setLastResult(lastResult);
        return cq;
    }

    @Nested
    @DisplayName("Tạo bộ thẻ từ vựng")
    class CreateCard {
        private final CreateCardSetRequest request = CreateCardSetRequest.builder()
                .name("Bộ N3").level("N3")
                .cardItem(List.of(new CreateCardItemRequest("水", "みず", "Nước", "danh từ"),
                        new CreateCardItemRequest("火", "ひ", "Lửa", "danh từ")))
                .build();

        @Test
        @DisplayName("Chưa đăng nhập -> UNAUTHORIZED, không lưu gì")
        void anonymous() {
            assertThatThrownBy(() -> flashCardService.createCard(request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.UNAUTHORIZED));
            verifyNoInteractions(cardSetRepository, cardItemRepository);
        }

        @Test
        @DisplayName("Admin tạo -> type 'he_thong', các thẻ được gắn vào bộ và lưu hàng loạt")
        @SuppressWarnings("unchecked")
        void admin_systemType() {
            login();
            CardSet mapped = new CardSet();
            when(cardSetMapping.toCardSet(request)).thenReturn(mapped);
            when(authenticationService.getRole(user)).thenReturn(List.of("ROLE_ADMIN"));
            when(cardItemMapping.toCardItem(any())).thenAnswer(inv -> new CardItem());

            flashCardService.createCard(request);

            assertThat(mapped.getType()).isEqualTo("he_thong");
            assertThat(mapped.getUser()).isSameAs(user);
            verify(cardSetRepository).save(mapped);
            ArgumentCaptor<List<CardItem>> captor = ArgumentCaptor.forClass(List.class);
            verify(cardItemRepository).saveAll(captor.capture());
            assertThat(captor.getValue()).hasSize(2)
                    .allSatisfy(item -> assertThat(item.getCardSet()).isSameAs(mapped));
        }

        @Test
        @DisplayName("Người dùng thường tạo -> type 'ca_nhan'")
        void user_personalType() {
            login();
            CardSet mapped = new CardSet();
            when(cardSetMapping.toCardSet(request)).thenReturn(mapped);
            when(authenticationService.getRole(user)).thenReturn(List.of("ROLE_USER"));
            when(cardItemMapping.toCardItem(any())).thenAnswer(inv -> new CardItem());

            flashCardService.createCard(request);

            assertThat(mapped.getType()).isEqualTo("ca_nhan");
        }
    }

    @Nested
    @DisplayName("Xem bộ thẻ / thẻ")
    class Query {
        @Test
        @DisplayName("Chưa đăng nhập -> chỉ lấy bộ thẻ hệ thống")
        void getCardSet_anonymous() {
            List<CardSetResponse> data = List.of(new CardSetResponse());
            when(cardSetRepository.getCardSetNotToken()).thenReturn(data);

            assertThat(flashCardService.getCardSet("ca_nhan")).isSameAs(data);
            verify(cardSetRepository, never()).getCardSet(any(), any());
        }

        @Test
        @DisplayName("Đã đăng nhập, type rỗng -> truyền null để lấy tất cả")
        void getCardSet_emptyTypeBecomesNull() {
            login();
            when(cardSetRepository.getCardSet(user.getId(), null)).thenReturn(List.of());

            flashCardService.getCardSet("");

            verify(cardSetRepository).getCardSet(user.getId(), null);
        }

        @Test
        @DisplayName("Xem thẻ của bộ cá nhân người khác -> FLASHCARD_INVALID")
        void getCardItem_otherUserPersonalSet() {
            login();
            when(cardSetRepository.findByPublicId(setPublicId))
                    .thenReturn(Optional.of(cardSet(10L, CardSet.KIND_VOCAB, "ca_nhan")));
            when(cardSetRepository.countCardSet(user.getId(), 10L)).thenReturn(1L);

            assertThatThrownBy(() -> flashCardService.getCardItem(setPublicId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.FLASHCARD_INVALID));
            verify(cardItemRepository, never()).getCardItem(any());
        }

        @Test
        @DisplayName("Bộ hệ thống -> không kiểm tra chủ sở hữu, trả về danh sách thẻ")
        void getCardItem_systemSet() {
            login();
            when(cardSetRepository.findByPublicId(setPublicId))
                    .thenReturn(Optional.of(cardSet(10L, CardSet.KIND_VOCAB, "he_thong")));
            List<CardItemResponse> items = List.of();
            when(cardItemRepository.getCardItem(10L)).thenReturn(items);

            assertThat(flashCardService.getCardItem(setPublicId)).isSameAs(items);
            verify(cardSetRepository, never()).countCardSet(any(), any());
        }

        @Test
        @DisplayName("Size trang > 15 -> bị giới hạn về 15")
        void getCardSetInfo_clampPageSize() {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(EMAIL, null, List.of()));
            when(cardSetRepository.getCardSetInfo(any())).thenReturn(Page.empty());

            flashCardService.getCardSetInfo(PageRequest.of(2, 100));

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(cardSetRepository).getCardSetInfo(captor.capture());
            assertThat(captor.getValue().getPageSize()).isEqualTo(15);
            assertThat(captor.getValue().getPageNumber()).isEqualTo(2);
        }

        @Test
        @DisplayName("Xem thông tin bộ thẻ khi chưa đăng nhập -> UNAUTHORIZED")
        void getCardSetInfo_anonymous() {
            assertThatThrownBy(() -> flashCardService.getCardSetInfo(PageRequest.of(0, 10)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.UNAUTHORIZED));
        }
    }

    @Nested
    @DisplayName("Sửa / xóa bộ thẻ từ vựng")
    class Modify {
        @Test
        @DisplayName("Cập nhật thẻ không thuộc bộ -> CARD_ITEM_NOT_FOUND, không lưu thẻ")
        void updateCardSet_itemNotInSet() {
            login();
            ownedSet(CardSet.KIND_VOCAB);
            UUID itemId = UUID.randomUUID();
            CardItemRequest item = new CardItemRequest();
            item.setCardItemPublicId(itemId);
            UpdateCardSetRequest req = new UpdateCardSetRequest();
            req.setPublicCardSetId(setPublicId);
            req.setItemList(List.of(item));
            when(cardItemRepository.findByPublicIdAndCardSet_Id(itemId, 10L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> flashCardService.updateCardSet(req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.CARD_ITEM_NOT_FOUND));
            verify(cardItemRepository, never()).saveAll(any());
        }

        @Test
        @DisplayName("Thêm thẻ từ vựng vào bộ thẻ câu hỏi -> CARD_SET_KIND_INVALID")
        void createCardItem_questionKind() {
            login();
            ownedSet(CardSet.KIND_QUESTION);

            assertThatThrownBy(() -> flashCardService.createCardItem(setPublicId, new CreateCardItemRequest()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.CARD_SET_KIND_INVALID));
            verify(cardItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Xóa bộ thẻ của người khác -> FLASHCARD_INVALID, không xóa gì")
        void deleteCardSet_notOwner() {
            login();
            when(cardSetRepository.findByPublicId(setPublicId))
                    .thenReturn(Optional.of(cardSet(10L, CardSet.KIND_VOCAB, "ca_nhan")));
            when(cardSetRepository.countCardSet(user.getId(), 10L)).thenReturn(1L);

            assertThatThrownBy(() -> flashCardService.deleteCardSet(setPublicId))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.FLASHCARD_INVALID));
            verify(cardSetRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Xóa bộ thẻ: xóa thẻ từ vựng, thẻ câu hỏi rồi mới xóa bộ")
        void deleteCardSet_order() {
            login();
            CardSet cs = ownedSet(CardSet.KIND_VOCAB);

            flashCardService.deleteCardSet(setPublicId);

            InOrder inOrder = inOrder(cardItemRepository, cardQuestionRepository, cardSetRepository);
            inOrder.verify(cardItemRepository).deleteByCardSetId(10L);
            inOrder.verify(cardQuestionRepository).deleteByCardSetId(10L);
            inOrder.verify(cardSetRepository).delete(cs);
        }
    }

    @Nested
    @DisplayName("Bộ thẻ của tôi")
    class MyCardSet {
        @Test
        @DisplayName("Kind không hợp lệ -> CARD_SET_KIND_INVALID")
        void invalidKind() {
            login();

            assertThatThrownBy(() -> flashCardService.getMyCardSet("abc", null))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.CARD_SET_KIND_INVALID));
        }

        @Test
        @DisplayName("Kind được chuẩn hóa và đánh dấu bộ đã chứa câu hỏi đang xem")
        void marksContainsQuestion() {
            login();
            UUID other = UUID.randomUUID();
            MyCardSetResponse a = MyCardSetResponse.builder().publicCardSetId(setPublicId).build();
            MyCardSetResponse b = MyCardSetResponse.builder().publicCardSetId(other).build();
            when(cardSetRepository.getMyCardSet(user.getId(), "QUESTION")).thenReturn(List.of(a, b));
            when(cardQuestionRepository.findCardSetPublicIdsContainingQuestion(user.getId(), 5L))
                    .thenReturn(List.of(setPublicId));

            List<MyCardSetResponse> result = flashCardService.getMyCardSet(" question ", 5L);

            assertThat(result.get(0).getContainsQuestion()).isTrue();
            assertThat(result.get(1).getContainsQuestion()).isFalse();
        }
    }

    @Nested
    @DisplayName("Lưu câu hỏi vào bộ thẻ câu hỏi")
    class AddQuestion {
        private final AddCardQuestionRequest request = new AddCardQuestionRequest(5L, attemptPublicId);

        @Test
        @DisplayName("Lượt thi chưa nộp -> EXAM_ATTEMPT_NOT_SUBMITTED")
        void attemptNotSubmitted() {
            login();
            ownedSet(CardSet.KIND_QUESTION);
            ExamAttempt attempt = submittedAttempt(1L);
            attempt.setStatus("IN_PROGRESS");
            when(examAttemptRepository.findByPublicId(attemptPublicId)).thenReturn(Optional.of(attempt));

            assertThatThrownBy(() -> flashCardService.addQuestionToCardSet(setPublicId, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_NOT_SUBMITTED));
        }

        @Test
        @DisplayName("Lượt thi của người khác -> EXAM_ATTEMPT_NOT_FOUND")
        void attemptOfOtherUser() {
            login();
            ownedSet(CardSet.KIND_QUESTION);
            ExamAttempt attempt = submittedAttempt(1L);
            attempt.setUser(User.builder().id(UUID.randomUUID()).build());
            when(examAttemptRepository.findByPublicId(attemptPublicId)).thenReturn(Optional.of(attempt));

            assertThatThrownBy(() -> flashCardService.addQuestionToCardSet(setPublicId, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));
        }

        @Test
        @DisplayName("Câu hỏi không thuộc bài thi của lượt thi -> QUESTION_NOT_VALID")
        void questionOfOtherExam() {
            login();
            ownedSet(CardSet.KIND_QUESTION);
            when(examAttemptRepository.findByPublicId(attemptPublicId)).thenReturn(Optional.of(submittedAttempt(1L)));
            when(questionRepository.findById(5L)).thenReturn(Optional.of(question(5L, 2L)));

            assertThatThrownBy(() -> flashCardService.addQuestionToCardSet(setPublicId, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_NOT_VALID));
        }

        @Test
        @DisplayName("Câu hỏi đã có trong bộ -> CARD_QUESTION_DUPLICATED")
        void duplicated() {
            login();
            ownedSet(CardSet.KIND_QUESTION);
            when(examAttemptRepository.findByPublicId(attemptPublicId)).thenReturn(Optional.of(submittedAttempt(1L)));
            when(questionRepository.findById(5L)).thenReturn(Optional.of(question(5L, 1L)));
            when(cardQuestionRepository.existsByCardSet_IdAndQuestion_Id(10L, 5L)).thenReturn(true);

            assertThatThrownBy(() -> flashCardService.addQuestionToCardSet(setPublicId, request))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.CARD_QUESTION_DUPLICATED));
            verify(cardQuestionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Thành công: lưu kèm lượt thi nguồn và đáp án đã chọn lúc thi")
        void success() {
            login();
            CardSet cs = ownedSet(CardSet.KIND_QUESTION);
            when(examAttemptRepository.findByPublicId(attemptPublicId)).thenReturn(Optional.of(submittedAttempt(1L)));
            Question q = question(5L, 1L);
            when(questionRepository.findById(5L)).thenReturn(Optional.of(q));
            when(cardQuestionRepository.existsByCardSet_IdAndQuestion_Id(10L, 5L)).thenReturn(false);
            when(studentAnswerRepository.getAllQuestionAnswer(99L, List.of(5L)))
                    .thenReturn(List.of(StudentAnswer.builder().question(q).selectedOption(option(7L, false)).build()));

            CardQuestionResponse result = flashCardService.addQuestionToCardSet(setPublicId, request);

            ArgumentCaptor<CardQuestion> captor = ArgumentCaptor.forClass(CardQuestion.class);
            verify(cardQuestionRepository).save(captor.capture());
            CardQuestion saved = captor.getValue();
            assertThat(saved.getCardSet()).isSameAs(cs);
            assertThat(saved.getQuestion()).isSameAs(q);
            assertThat(saved.getSourceAttemptId()).isEqualTo(attemptPublicId);
            assertThat(saved.getWrongOptionId()).isEqualTo(7L);
            assertThat(result.getQuestionId()).isEqualTo(5L);
            assertThat(result.getPublicCardSetId()).isEqualTo(setPublicId);
        }

        @Test
        @DisplayName("Lưu câu sai: bỏ câu đúng, bỏ qua câu đã có, thêm câu sai / bỏ trống")
        @SuppressWarnings("unchecked")
        void addWrongQuestions_countsAddedAndSkipped() {
            login();
            ownedSet(CardSet.KIND_QUESTION);
            when(examAttemptRepository.findByPublicId(attemptPublicId)).thenReturn(Optional.of(submittedAttempt(1L)));
            Question q1 = question(1L, 1L); // trả lời đúng -> bỏ
            Question q2 = question(2L, 1L); // trả lời sai, đã có trong bộ -> skipped
            Question q3 = question(3L, 1L); // trả lời sai -> added
            Question q4 = question(4L, 1L); // bỏ trống -> added
            when(studentAnswerRepository.getAllQuestionBJT(99L)).thenReturn(List.of(
                    StudentAnswer.builder().question(q1).selectedOption(option(11L, true)).build(),
                    StudentAnswer.builder().question(q2).selectedOption(option(21L, false)).build(),
                    StudentAnswer.builder().question(q3).selectedOption(option(31L, false)).build()));
            when(cardQuestionRepository.findQuestionIdsByCardSetId(10L)).thenReturn(List.of(2L));
            when(questionRepository.findAllByExamId(1L)).thenReturn(List.of(q1, q2, q3, q4));

            AddWrongCardQuestionResponse result = flashCardService.addWrongQuestionsToCardSet(
                    setPublicId, new AddWrongCardQuestionRequest(attemptPublicId));

            assertThat(result.getAdded()).isEqualTo(2);
            assertThat(result.getSkipped()).isEqualTo(1);
            ArgumentCaptor<List<CardQuestion>> captor = ArgumentCaptor.forClass(List.class);
            verify(cardQuestionRepository).saveAll(captor.capture());
            assertThat(captor.getValue()).extracting(cq -> cq.getQuestion().getId()).containsExactly(3L, 4L);
            assertThat(captor.getValue()).extracting(CardQuestion::getWrongOptionId).containsExactly(31L, null);
        }
    }

    @Nested
    @DisplayName("Ôn tập thẻ câu hỏi")
    class Review {
        @Test
        @DisplayName("Mode không hợp lệ -> CARD_QUESTION_MODE_INVALID")
        void invalidMode() {
            login();
            ownedSet(CardSet.KIND_QUESTION);

            assertThatThrownBy(() -> flashCardService.getCardSetQuestions(setPublicId, "random"))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.CARD_QUESTION_MODE_INVALID));
        }

        @Test
        @DisplayName("Mode unmastered: chỉ trả câu chưa thuộc, total và masteredCount tính trên toàn bộ")
        void unmasteredFilter() {
            login();
            CardSet cs = ownedSet(CardSet.KIND_QUESTION);
            Question q1 = question(1L, 1L);
            Question q2 = question(2L, 1L);
            when(cardQuestionRepository.findReviewByCardSetId(10L)).thenReturn(List.of(
                    cardQuestion(q1, cs, true, true), cardQuestion(q2, cs, false, null)));
            when(optionRepository.getOptionByQuestionId(List.of(2L)))
                    .thenReturn(List.of(new OptionFieldResponse(21L, "A", 2L), new OptionFieldResponse(22L, "B", 2L)));

            CardSetQuestionsResponse result = flashCardService.getCardSetQuestions(setPublicId, " UNMASTERED ");

            assertThat(result.getMode()).isEqualTo("unmastered");
            assertThat(result.getTotal()).isEqualTo(2);
            assertThat(result.getMasteredCount()).isEqualTo(1);
            assertThat(result.getItems()).hasSize(1);
            CardQuestionReviewResponse item = result.getItems().get(0);
            assertThat(item.getQuestionId()).isEqualTo(2L);
            assertThat(item.getPartName()).isEqualTo("Phần 1");
            assertThat(item.getExamTitle()).isEqualTo("Đề BJT 01");
            assertThat(item.getOptions()).extracting(OptionFieldResponse::getOptionId).containsExactly(21L, 22L);
        }

        @Test
        @DisplayName("Bộ thẻ rỗng -> không truy vấn đáp án")
        void emptySet_noOptionQuery() {
            login();
            ownedSet(CardSet.KIND_QUESTION);
            when(cardQuestionRepository.findReviewByCardSetId(10L)).thenReturn(List.of());

            CardSetQuestionsResponse result = flashCardService.getCardSetQuestions(setPublicId, null);

            assertThat(result.getMode()).isEqualTo("all");
            assertThat(result.getItems()).isEmpty();
            verifyNoInteractions(optionRepository);
        }
    }

    @Nested
    @DisplayName("Chấm thẻ câu hỏi")
    class Answer {
        private final UUID cqId = UUID.randomUUID();

        private CardQuestion stored(Boolean lastResult, Boolean mastered) {
            Question q = question(5L, 1L);
            q.setOptions(new ArrayList<>(List.of(option(51L, true), option(52L, false))));
            CardQuestion cq = cardQuestion(q, cardSet(10L, CardSet.KIND_QUESTION, "ca_nhan"), mastered, lastResult);
            cq.setPublicId(cqId);
            cq.setCorrectCount(1);
            cq.setWrongCount(0);
            return cq;
        }

        @Test
        @DisplayName("Đúng 2 lần liên tiếp -> mastered, trả kèm lời giải")
        void correctTwice_mastered() {
            login();
            CardQuestion cq = stored(true, false);
            when(cardQuestionRepository.findWithCardSetByPublicId(cqId)).thenReturn(Optional.of(cq));
            Explanation exp = new Explanation();
            exp.setExplanation("Vì A đúng");
            when(explanationRepository.findByQuestionIdIn(List.of(5L))).thenReturn(List.of(exp));

            AnswerCardQuestionResponse result = flashCardService.answerCardQuestion(cqId, new AnswerCardQuestionRequest(51L));

            assertThat(result.getCorrect()).isTrue();
            assertThat(result.getCorrectCount()).isEqualTo(2);
            assertThat(result.getMastered()).isTrue();
            assertThat(result.getCorrectOptionId()).isEqualTo(51L);
            assertThat(result.getExplanation()).isEqualTo("Vì A đúng");
            assertThat(cq.getLastResult()).isTrue();
            assertThat(cq.getLastReviewedAt()).isNotNull();
            verify(cardQuestionRepository).save(cq);
        }

        @Test
        @DisplayName("Đúng lần đầu (lần trước sai/chưa ôn) -> chưa mastered")
        void correctFirstTime_notMastered() {
            login();
            CardQuestion cq = stored(null, false);
            when(cardQuestionRepository.findWithCardSetByPublicId(cqId)).thenReturn(Optional.of(cq));
            when(explanationRepository.findByQuestionIdIn(anyList())).thenReturn(List.of());

            AnswerCardQuestionResponse result = flashCardService.answerCardQuestion(cqId, new AnswerCardQuestionRequest(51L));

            assertThat(result.getMastered()).isFalse();
        }

        @Test
        @DisplayName("Trả lời sai -> tăng wrongCount và bỏ mastered")
        void wrong_resetsMastered() {
            login();
            CardQuestion cq = stored(true, true);
            when(cardQuestionRepository.findWithCardSetByPublicId(cqId)).thenReturn(Optional.of(cq));
            when(explanationRepository.findByQuestionIdIn(anyList())).thenReturn(List.of());

            AnswerCardQuestionResponse result = flashCardService.answerCardQuestion(cqId, new AnswerCardQuestionRequest(52L));

            assertThat(result.getCorrect()).isFalse();
            assertThat(result.getWrongCount()).isEqualTo(1);
            assertThat(result.getMastered()).isFalse();
            assertThat(cq.getLastResult()).isFalse();
        }

        @Test
        @DisplayName("Đáp án không thuộc câu hỏi -> OPTION_NOT_IN_EXAM, không lưu")
        void optionNotInQuestion() {
            login();
            when(cardQuestionRepository.findWithCardSetByPublicId(cqId)).thenReturn(Optional.of(stored(null, false)));

            assertThatThrownBy(() -> flashCardService.answerCardQuestion(cqId, new AnswerCardQuestionRequest(999L)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.OPTION_NOT_IN_EXAM));
            verify(cardQuestionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Thẻ thuộc bộ của người khác -> FLASHCARD_INVALID")
        void otherUsersCard() {
            login();
            CardQuestion cq = stored(null, false);
            cq.getCardSet().setUser(User.builder().id(UUID.randomUUID()).build());
            when(cardQuestionRepository.findWithCardSetByPublicId(cqId)).thenReturn(Optional.of(cq));

            assertThatThrownBy(() -> flashCardService.answerCardQuestion(cqId, new AnswerCardQuestionRequest(51L)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.FLASHCARD_INVALID));
            verify(cardQuestionRepository, never()).save(any());
        }
    }
}
