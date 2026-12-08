package features.exam.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.request.*;
import com.example.exam_system.features.exam.dto.response.*;
import com.example.exam_system.features.exam.entity.*;
import com.example.exam_system.features.exam.mapper.ExamDetailMapping;
import com.example.exam_system.features.exam.mapper.ExamMapping;
import com.example.exam_system.features.exam.mapper.ExamUpdateMapping;
import com.example.exam_system.features.exam.repository.*;
import com.example.exam_system.features.exam.repository.projection.ExamProjection;
import com.example.exam_system.features.exam.service.ExamService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamServiceTest {

    @Mock ExamRepository examRepository;
    @Mock UserService userService;
    @Mock ExamPartRepository examPartRepository;
    @Mock QuestionRepository questionRepository;
    @Mock OptionRepository optionRepository;
    @Mock ExamCommentRepository examCommentRepository;
    @Mock ExplanationRepository explanationRepository;
    @Mock ExamMapping examMapping;
    @Mock ExamDetailMapping examDetailMapping;
    @Mock ExamUpdateMapping examUpdateMapping;

    @InjectMocks ExamService examService;

    private final UUID examPublicId = UUID.randomUUID();

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    // ===== Helper =====

    private ErrorCode errorOf(Throwable t) {
        return ((AppException) t).getErrorCode();
    }

    private Exam exam(String type) {
        Exam exam = new Exam();
        exam.setId(1L);
        exam.setPublicId(examPublicId);
        exam.setTitle("Đề BJT 01");
        exam.setExamType(type);
        return exam;
    }

    private ExamPart part(Long id, int order, int duration, Exam exam) {
        ExamPart part = new ExamPart();
        part.setId(id);
        part.setName("Phần " + order);
        part.setOrderIndex(order);
        part.setDuration(duration);
        part.setExam(exam);
        return part;
    }

    private Question question(Long id, ExamPart part, double weight) {
        Question question = new Question();
        question.setId(id);
        question.setContent("Câu " + id);
        question.setExamPart(part);
        question.setScoreWeight(weight);
        return question;
    }

    private Option option(Long id, Question question, boolean correct) {
        Option option = new Option();
        option.setId(id);
        option.setQuestion(question);
        option.setIsCorrect(correct);
        return option;
    }

    private CreateQuestionRequest createQuestion(String content, double weight, String explanation) {
        return CreateQuestionRequest.builder()
                .content(content)
                .scoreWeight(weight)
                .explanation(explanation)
                .options(List.of(
                        CreateOptionRequest.builder().content("A").isCorrect(true).build(),
                        CreateOptionRequest.builder().content("B").isCorrect(false).build()))
                .build();
    }

    private CreateExamRequest createRequest(String type, String level, List<CreateExamPartRequest> parts) {
        return CreateExamRequest.builder()
                .title("  Đề mới  ").examType(type).level(level).difficulty(2).price(0.0)
                .parts(parts).build();
    }

    // Màn hình chi tiết admin được gọi ở cuối các hàm create/update/delete
    private void stubAdminDetail() {
        when(examRepository.getExamDetailForAdmin(any()))
                .thenReturn(Optional.of(new AdminExamDetailResponse()));
    }

    // ===== Test =====

    @Nested
    @DisplayName("Danh sách bài thi cho người dùng")
    class GetExam {
        private final Pageable pageable = PageRequest.of(0, 10);

        @Test
        @DisplayName("Chưa đăng nhập: dùng query không token, list rỗng được chuyển thành null")
        void anonymous_usesNoTokenQuery() {
            when(examRepository.getExamNoToken(null, null, null, null, null, pageable))
                    .thenReturn(new PageImpl<>(List.of(mock(ExamProjection.class)), pageable, 1));
            when(examMapping.toExamResponse(any())).thenReturn(new ExamResponse());

            Page<ExamResponse> result = examService.getExam(List.of(), List.of(), List.of(), null, null, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
            verify(examRepository, never()).getExam(any(), any(), any(), any(), any(), any(), any());
            verifyNoInteractions(userService);
        }

        @Test
        @DisplayName("Đã đăng nhập: truy vấn theo id người dùng")
        void loggedIn_usesUserQuery() {
            UUID userId = UUID.randomUUID();
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("a@gmail.com", null, List.of()));
            when(userService.findByEmail("a@gmail.com")).thenReturn(User.builder().id(userId).build());
            when(examRepository.getExam(userId, List.of("BJT"), null, null, null, null, pageable))
                    .thenReturn(new PageImpl<>(List.of(), pageable, 0));

            examService.getExam(List.of("BJT"), null, null, null, null, pageable);

            verify(examRepository, never()).getExamNoToken(any(), any(), any(), any(), any(), any());
        }
    }

    @Nested
    @DisplayName("Lấy đề để làm bài")
    class GetQuestionTest {
        @Test
        @DisplayName("Không tìm thấy bài thi -> EXAM_NOT_FOUND")
        void notFound() {
            when(examRepository.getExamForAttempt(examPublicId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> examService.getQuestionTest(examPublicId, List.of(10L)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_NOT_FOUND));
        }

        @Test
        @DisplayName("Gom đáp án vào câu hỏi, câu hỏi vào phần thi; JLPT là đề nhiều phần")
        void groupsOptionsAndQuestions() {
            List<Long> partIds = List.of(10L, 20L);
            ExamFieldResponse exam = new ExamFieldResponse(examPublicId, "JLPT N3", "JLPT", 100, "N3");
            PartFieldResponse p1 = new PartFieldResponse(10L, "Từ vựng", 30);
            PartFieldResponse p2 = new PartFieldResponse(20L, "Ngữ pháp", 70);
            QuestionFieldResponse q1 = new QuestionFieldResponse(100L, "Câu 1", 10L);
            QuestionFieldResponse q2 = new QuestionFieldResponse(101L, "Câu 2", 10L);
            QuestionFieldResponse q3 = new QuestionFieldResponse(200L, "Câu 3", 20L);
            OptionFieldResponse o1 = new OptionFieldResponse(1L, "A", 100L);
            OptionFieldResponse o2 = new OptionFieldResponse(2L, "B", 100L);
            OptionFieldResponse o3 = new OptionFieldResponse(3L, "C", 200L);

            when(examRepository.getExamForAttempt(examPublicId)).thenReturn(Optional.of(exam));
            when(examPartRepository.getAllExamPart(partIds)).thenReturn(List.of(p1, p2));
            when(questionRepository.getQuestionByPartId(partIds)).thenReturn(List.of(q1, q2, q3));
            when(optionRepository.getOptionByQuestionId(List.of(100L, 101L, 200L))).thenReturn(List.of(o1, o2, o3));

            ExamFieldResponse result = examService.getQuestionTest(examPublicId, partIds);

            assertThat(result.isMultiPart()).isTrue();
            assertThat(result.getPartList()).containsExactly(p1, p2);
            assertThat(p1.getQuestionList()).containsExactly(q1, q2);
            assertThat(p2.getQuestionList()).containsExactly(q3);
            assertThat(q1.getOptionList()).containsExactly(o1, o2);
            assertThat(q2.getOptionList()).isNull(); // câu không có đáp án
            assertThat(q3.getOptionList()).containsExactly(o3);
        }

        @Test
        @DisplayName("BJT không phải đề nhiều phần")
        void bjt_notMultiPart() {
            ExamFieldResponse exam = new ExamFieldResponse(examPublicId, "BJT", "BJT", 100, null);
            when(examRepository.getExamForAttempt(examPublicId)).thenReturn(Optional.of(exam));

            assertThat(examService.getQuestionTest(examPublicId, List.of()).isMultiPart()).isFalse();
        }
    }

    @Nested
    @DisplayName("Chi tiết bài thi cho admin")
    class AdminDetail {
        @Test
        @DisplayName("Bài thi chưa có phần thi -> trả về sớm, không truy vấn câu hỏi")
        void noPart_returnsEarly() {
            stubAdminDetail();

            AdminExamDetailResponse result = examService.getExamDetailForAdmin(examPublicId);

            assertThat(result.getParts()).isEmpty();
            verifyNoInteractions(questionRepository, optionRepository, explanationRepository);
        }

        @Test
        @DisplayName("Gắn đáp án + lời giải thích vào câu hỏi; câu/phần không có dữ liệu nhận list rỗng")
        void mapsChildren() {
            stubAdminDetail();
            AdminPartResponse p1 = new AdminPartResponse(10L, "Phần 1", 30);
            AdminPartResponse p2 = new AdminPartResponse(20L, "Phần 2", 30);
            AdminQuestionResponse q1 = new AdminQuestionResponse(100L, "Câu 1", 400.0, 10L);
            AdminQuestionResponse q2 = new AdminQuestionResponse(101L, "Câu 2", 400.0, 10L);
            AdminOptionResponse o1 = AdminOptionResponse.builder().optionId(1L).questionId(100L).build();
            AdminExplanationResponse ex1 = AdminExplanationResponse.builder().explanationId(5L).questionId(100L).build();

            when(examPartRepository.getPartForAdmin(examPublicId)).thenReturn(List.of(p1, p2));
            when(questionRepository.getQuestionForAdmin(List.of(10L, 20L))).thenReturn(List.of(q1, q2));
            when(optionRepository.getOptionForAdmin(List.of(100L, 101L))).thenReturn(List.of(o1));
            when(explanationRepository.getExplanationForAdmin(List.of(100L, 101L))).thenReturn(List.of(ex1));

            AdminExamDetailResponse result = examService.getExamDetailForAdmin(examPublicId);

            assertThat(result.getParts()).containsExactly(p1, p2);
            assertThat(p1.getQuestions()).containsExactly(q1, q2);
            assertThat(p2.getQuestions()).isEmpty();
            assertThat(q1.getOptions()).containsExactly(o1);
            assertThat(q1.getExplanation()).isSameAs(ex1);
            assertThat(q2.getOptions()).isEmpty();
            assertThat(q2.getExplanation()).isNull();
        }
    }

    @Nested
    @DisplayName("Admin tạo bài thi")
    class CreateExam {
        @Test
        @DisplayName("Loại bài thi không hợp lệ -> EXAM_TYPE_INVALID")
        void invalidType() {
            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("TOEIC", null, List.of())))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_TYPE_INVALID));
            verifyNoInteractions(examRepository);
        }

        @Test
        @DisplayName("JLPT với cấp độ không hợp lệ -> EXAM_LEVEL_INVALID")
        void jlptInvalidLevel() {
            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("jlpt", "N6", List.of())))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_LEVEL_INVALID));
        }

        @Test
        @DisplayName("Trùng tiêu đề -> EXAM_EXIST")
        void titleExists() {
            CreateExamRequest req = createRequest("BJT", null, List.of());
            when(examRepository.existsByTitle(req.getTitle())).thenReturn(true);

            assertThatThrownBy(() -> examService.createExamForAdmin(req))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_EXIST));
        }

        @Test
        @DisplayName("Hai câu hỏi trùng nội dung trong cùng request -> QUESTION_CONTENT_EXIST")
        void duplicateContentInRequest() {
            CreateExamPartRequest part = CreateExamPartRequest.builder().name("P1").duration(30)
                    .questions(List.of(createQuestion("Câu A", 400, null), createQuestion("Câu A", 400, null)))
                    .build();

            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("BJT", null, List.of(part))))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_CONTENT_EXIST));
            verify(examRepository, never()).save(any());
        }

        @Test
        @DisplayName("Câu hỏi trùng với câu đã có trong DB -> QUESTION_CONTENT_EXIST")
        void duplicateContentInDb() {
            CreateExamPartRequest part = CreateExamPartRequest.builder().name("P1").duration(30)
                    .questions(List.of(createQuestion("Câu A", 800, null))).build();
            when(questionRepository.findDuplicateContent(List.of("Câu A"), List.of(-1L))).thenReturn(List.of("Câu A"));

            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("BJT", null, List.of(part))))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_CONTENT_EXIST));
        }

        @Test
        @DisplayName("Câu hỏi chỉ có 1 đáp án -> QUESTION_OPTIONS_INVALID")
        void notEnoughOptions() {
            CreateQuestionRequest q = CreateQuestionRequest.builder().content("Câu A").scoreWeight(800.0)
                    .options(List.of(CreateOptionRequest.builder().content("A").isCorrect(true).build())).build();
            CreateExamPartRequest part = CreateExamPartRequest.builder().name("P1").duration(30).questions(List.of(q)).build();

            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("BJT", null, List.of(part))))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_OPTIONS_INVALID));
        }

        @Test
        @DisplayName("Câu hỏi có 2 đáp án đúng -> QUESTION_CORRECT_OPTION_INVALID")
        void twoCorrectOptions() {
            CreateQuestionRequest q = CreateQuestionRequest.builder().content("Câu A").scoreWeight(800.0)
                    .options(List.of(
                            CreateOptionRequest.builder().content("A").isCorrect(true).build(),
                            CreateOptionRequest.builder().content("B").isCorrect(true).build()))
                    .build();
            CreateExamPartRequest part = CreateExamPartRequest.builder().name("P1").duration(30).questions(List.of(q)).build();

            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("BJT", null, List.of(part))))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_CORRECT_OPTION_INVALID));
        }

        @Test
        @DisplayName("Tổng trọng số lệch khỏi maxScore -> SCORE_WEIGHT_INVALID, không lưu gì")
        void scoreWeightInvalid() {
            CreateExamPartRequest part = CreateExamPartRequest.builder().name("P1").duration(30)
                    .questions(List.of(createQuestion("Câu A", 400, null), createQuestion("Câu B", 399, null)))
                    .build();

            assertThatThrownBy(() -> examService.createExamForAdmin(createRequest("BJT", null, List.of(part))))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.SCORE_WEIGHT_INVALID));
            verify(examRepository, never()).save(any());
            verify(examPartRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("JLPT 32 câu x 5.63 (lệch 0.16 = đúng ngưỡng làm tròn) vẫn hợp lệ")
        void jlptRoundingTolerance() {
            List<CreateQuestionRequest> questions = new ArrayList<>();
            for (int i = 0; i < 32; i++) {
                questions.add(createQuestion("Câu " + i, 5.63, null));
            }
            CreateExamPartRequest part = CreateExamPartRequest.builder().name("P1").duration(30).questions(questions).build();
            stubAdminDetail();

            examService.createExamForAdmin(createRequest("JLPT", " n3 ", List.of(part)));

            ArgumentCaptor<Exam> examCaptor = ArgumentCaptor.forClass(Exam.class);
            verify(examRepository).save(examCaptor.capture());
            assertThat(examCaptor.getValue().getMaxScore()).isEqualTo(180L);
            assertThat(examCaptor.getValue().getLevel()).isEqualTo("N3");
        }

        @Test
        @DisplayName("Thành công (BJT): tính maxScore/totalQuestion/duration, orderIndex, bỏ level, chỉ lưu giải thích có nội dung")
        @SuppressWarnings("unchecked")
        void success_bjt() {
            CreateExamPartRequest part1 = CreateExamPartRequest.builder().name(" Nghe ").duration(30)
                    .questions(List.of(createQuestion("Câu A", 400, "Vì A đúng"), createQuestion("Câu B", 400, "  ")))
                    .build();
            CreateExamPartRequest part2 = CreateExamPartRequest.builder().name("Đọc").duration(45).build();
            stubAdminDetail();

            examService.createExamForAdmin(createRequest("bjt", "N3", List.of(part1, part2)));

            ArgumentCaptor<Exam> examCaptor = ArgumentCaptor.forClass(Exam.class);
            verify(examRepository).save(examCaptor.capture());
            Exam saved = examCaptor.getValue();
            assertThat(saved.getTitle()).isEqualTo("Đề mới");
            assertThat(saved.getExamType()).isEqualTo("BJT");
            assertThat(saved.getLevel()).isNull();
            assertThat(saved.getMaxScore()).isEqualTo(800L);
            assertThat(saved.getTotalQuestion()).isEqualTo(2L);
            assertThat(saved.getDuration()).isEqualTo(75);
            assertThat(saved.getUserCount()).isZero();

            ArgumentCaptor<List<ExamPart>> partCaptor = ArgumentCaptor.forClass(List.class);
            verify(examPartRepository).saveAll(partCaptor.capture());
            assertThat(partCaptor.getValue()).extracting(ExamPart::getName).containsExactly("Nghe", "Đọc");
            assertThat(partCaptor.getValue()).extracting(ExamPart::getOrderIndex).containsExactly(1, 2);

            ArgumentCaptor<List<Option>> optionCaptor = ArgumentCaptor.forClass(List.class);
            verify(optionRepository).saveAll(optionCaptor.capture());
            assertThat(optionCaptor.getValue()).hasSize(4);

            ArgumentCaptor<List<Explanation>> explanationCaptor = ArgumentCaptor.forClass(List.class);
            verify(explanationRepository).saveAll(explanationCaptor.capture());
            assertThat(explanationCaptor.getValue()).extracting(Explanation::getExplanation).containsExactly("Vì A đúng");

            // Lưu theo thứ tự khóa ngoại
            InOrder inOrder = inOrder(examRepository, examPartRepository, questionRepository, optionRepository);
            inOrder.verify(examRepository).save(any());
            inOrder.verify(examPartRepository).saveAll(anyList());
            inOrder.verify(questionRepository).saveAll(anyList());
            inOrder.verify(optionRepository).saveAll(anyList());
        }
    }

    @Nested
    @DisplayName("Admin cập nhật bài thi")
    class UpdateExam {
        private Exam exam;
        private ExamPart part1;
        private ExamPart part2;
        private Question q1;
        private Option o1;
        private Option o2;

        @BeforeEach
        void setUp() {
            exam = exam("BJT");
            part1 = part(10L, 1, 30, exam);
            part2 = part(20L, 2, 30, exam);
            q1 = question(100L, part1, 800);
            o1 = option(1000L, q1, true);
            o2 = option(1001L, q1, false);
            when(examRepository.findByPublicId(examPublicId)).thenReturn(Optional.of(exam));
        }

        private void stubLoadEntities() {
            when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L)).thenReturn(List.of(part1, part2));
            when(questionRepository.findAllByExamId(1L)).thenReturn(new ArrayList<>(List.of(q1)));
            when(optionRepository.findAllByExamId(1L)).thenReturn(List.of(o1, o2));
        }

        private UpdateExamRequest request(UpdatePartRequest... parts) {
            return UpdateExamRequest.builder().title("Đề BJT 01").examType("BJT").parts(List.of(parts)).build();
        }

        @Test
        @DisplayName("Trùng tiêu đề với bài thi khác -> EXAM_EXIST")
        void titleExists() {
            when(examRepository.existsByTitleAndIdNot("Đề BJT 01", 1L)).thenReturn(true);

            assertThatThrownBy(() -> examService.updateExamForAdmin(examPublicId, request()))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_EXIST));
            verify(examRepository, never()).save(any());
        }

        @Test
        @DisplayName("Phần thi không thuộc bài thi -> PART_NOT_IN_EXAM")
        void partNotInExam() {
            stubLoadEntities();
            UpdatePartRequest part = UpdatePartRequest.builder().partId(999L).build();

            assertThatThrownBy(() -> examService.updateExamForAdmin(examPublicId, request(part)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.PART_NOT_IN_EXAM));
        }

        @Test
        @DisplayName("Câu hỏi gửi lên nằm ở phần thi khác -> QUESTION_NOT_IN_EXAM")
        void questionInOtherPart() {
            stubLoadEntities();
            UpdateQuestionRequest q = UpdateQuestionRequest.builder().questionId(100L).content("Câu 100").build();
            UpdatePartRequest part = UpdatePartRequest.builder().partId(20L).questions(List.of(q)).build();

            assertThatThrownBy(() -> examService.updateExamForAdmin(examPublicId, request(part)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_NOT_IN_EXAM));
        }

        @Test
        @DisplayName("Sau khi sửa đáp án, câu hỏi có 2 đáp án đúng -> QUESTION_CORRECT_OPTION_INVALID")
        void updateOption_twoCorrect() {
            stubLoadEntities();
            // Giả lập MapStruct: chép isCorrect từ request vào entity
            doAnswer(inv -> {
                Option option = inv.getArgument(0);
                UpdateOptionRequest req = inv.getArgument(1);
                option.setIsCorrect(req.getIsCorrect());
                return null;
            }).when(examUpdateMapping).toUpdateOption(any(), any());
            UpdateQuestionRequest q = UpdateQuestionRequest.builder().questionId(100L).content("Câu 100")
                    .options(List.of(UpdateOptionRequest.builder().optionId(1001L).isCorrect(true).build()))
                    .build();
            UpdatePartRequest part = UpdatePartRequest.builder().partId(10L).questions(List.of(q)).build();

            assertThatThrownBy(() -> examService.updateExamForAdmin(examPublicId, request(part)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_CORRECT_OPTION_INVALID));
            verify(examRepository, never()).save(any());
        }

        @Test
        @DisplayName("Đáp án không thuộc câu hỏi -> OPTION_NOT_IN_EXAM")
        void optionNotInQuestion() {
            stubLoadEntities();
            UpdateQuestionRequest q = UpdateQuestionRequest.builder().questionId(100L).content("Câu 100")
                    .options(List.of(UpdateOptionRequest.builder().optionId(9999L).isCorrect(true).build()))
                    .build();
            UpdatePartRequest part = UpdatePartRequest.builder().partId(10L).questions(List.of(q)).build();

            assertThatThrownBy(() -> examService.updateExamForAdmin(examPublicId, request(part)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.OPTION_NOT_IN_EXAM));
        }

        @Test
        @DisplayName("Thêm câu hỏi mới (questionId null): lưu câu + đáp án, tính lại tổng số câu")
        @SuppressWarnings("unchecked")
        void addNewQuestion() {
            stubLoadEntities();
            stubAdminDetail();
            q1.setScoreWeight(400.0); // câu cũ 400 + câu mới 400 = 800
            UpdateQuestionRequest oldQ = UpdateQuestionRequest.builder().questionId(100L).content("Câu 100").build();
            UpdateQuestionRequest newQ = UpdateQuestionRequest.builder().content("Câu mới").scoreWeight(400.0)
                    .explanation(UpdateExplanationRequest.builder().explanation("Giải thích").build())
                    .options(List.of(
                            UpdateOptionRequest.builder().content("A").isCorrect(true).build(),
                            UpdateOptionRequest.builder().content("B").isCorrect(false).build()))
                    .build();
            UpdatePartRequest part = UpdatePartRequest.builder().partId(10L).questions(List.of(oldQ, newQ)).build();

            examService.updateExamForAdmin(examPublicId, request(part));

            ArgumentCaptor<List<Question>> questionCaptor = ArgumentCaptor.forClass(List.class);
            verify(questionRepository).saveAll(questionCaptor.capture());
            assertThat(questionCaptor.getValue()).singleElement()
                    .satisfies(q -> {
                        assertThat(q.getContent()).isEqualTo("Câu mới");
                        assertThat(q.getExamPart()).isSameAs(part1);
                    });
            verify(optionRepository).saveAll(anyList());
            verify(explanationRepository).saveAll(anyList());
            assertThat(exam.getTotalQuestion()).isEqualTo(2L);
            assertThat(exam.getDuration()).isEqualTo(60);
            verify(examRepository).save(exam);
        }

        @Test
        @DisplayName("Câu mới gửi kèm optionId -> OPTION_NOT_IN_EXAM")
        void newQuestionWithOptionId() {
            stubLoadEntities();
            UpdateQuestionRequest newQ = UpdateQuestionRequest.builder().content("Câu mới")
                    .options(List.of(
                            UpdateOptionRequest.builder().optionId(1000L).isCorrect(true).build(),
                            UpdateOptionRequest.builder().isCorrect(false).build()))
                    .build();
            UpdatePartRequest part = UpdatePartRequest.builder().partId(10L).questions(List.of(newQ)).build();

            assertThatThrownBy(() -> examService.updateExamForAdmin(examPublicId, request(part)))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.OPTION_NOT_IN_EXAM));
        }
    }

    @Nested
    @DisplayName("Admin thêm / xóa phần thi, câu hỏi")
    class PartAndQuestion {
        private Exam exam;

        @BeforeEach
        void setUp() {
            exam = exam("BJT");
            when(examRepository.findByPublicId(examPublicId)).thenReturn(Optional.of(exam));
        }

        @Test
        @DisplayName("Thêm phần thi: orderIndex = lớn nhất + 1, tính lại duration")
        void createPart() {
            ExamPart p1 = part(10L, 1, 30, exam);
            ExamPart p2 = part(20L, 3, 20, exam);
            when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L)).thenReturn(new ArrayList<>(List.of(p1, p2)));
            stubAdminDetail();

            examService.createPartForAdmin(examPublicId, CreatePartRequest.builder().name(" Mới ").duration(15).build());

            ArgumentCaptor<ExamPart> captor = ArgumentCaptor.forClass(ExamPart.class);
            verify(examPartRepository).save(captor.capture());
            assertThat(captor.getValue().getOrderIndex()).isEqualTo(4);
            assertThat(captor.getValue().getName()).isEqualTo("Mới");
            assertThat(exam.getDuration()).isEqualTo(65);
            verify(examRepository).save(exam);
        }

        @Test
        @DisplayName("Xóa phần thi khi bài thi đã có người làm -> EXAM_HAS_ATTEMPT")
        void deletePart_hasAttempt() {
            when(examRepository.existsAttemptByExamId(1L)).thenReturn(true);

            assertThatThrownBy(() -> examService.deletePartForAdmin(examPublicId, 10L))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.EXAM_HAS_ATTEMPT));
            verify(examPartRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Xóa phần thi cuối cùng -> PART_LAST_DELETE")
        void deletePart_lastPart() {
            when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L)).thenReturn(List.of(part(10L, 1, 30, exam)));

            assertThatThrownBy(() -> examService.deletePartForAdmin(examPublicId, 10L))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.PART_LAST_DELETE));
            verify(examPartRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Câu hỏi trong phần thi đã có bình luận -> QUESTION_IN_USE, không xóa gì")
        void deletePart_questionInUse() {
            when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L))
                    .thenReturn(List.of(part(10L, 1, 30, exam), part(20L, 2, 30, exam)));
            when(questionRepository.findIdByPartId(20L)).thenReturn(List.of(200L));
            when(questionRepository.existsCommentByQuestionIds(List.of(200L))).thenReturn(true);

            assertThatThrownBy(() -> examService.deletePartForAdmin(examPublicId, 20L))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_IN_USE));
            verify(questionRepository, never()).deleteByIds(anyList());
            verify(examPartRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Xóa phần thi thành công: xóa theo thứ tự khóa ngoại, đánh lại thứ tự, chia đều trọng số")
        void deletePart_success() {
            ExamPart p1 = part(10L, 1, 30, exam);
            ExamPart p2 = part(20L, 2, 20, exam);
            ExamPart p3 = part(30L, 3, 10, exam);
            Question q1 = question(100L, p1, 200);
            Question q2 = question(101L, p1, 200);
            Question q3 = question(300L, p3, 200);
            when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L))
                    .thenReturn(List.of(p1, p2, p3), List.of(p1, p3));
            when(questionRepository.findIdByPartId(20L)).thenReturn(List.of(200L));
            when(questionRepository.findAllByExamId(1L)).thenReturn(List.of(q1, q2, q3));
            stubAdminDetail();

            examService.deletePartForAdmin(examPublicId, 20L);

            InOrder inOrder = inOrder(explanationRepository, optionRepository, questionRepository, examPartRepository);
            inOrder.verify(explanationRepository).deleteByQuestionIds(List.of(200L));
            inOrder.verify(optionRepository).deleteByQuestionIds(List.of(200L));
            inOrder.verify(questionRepository).deleteByIds(List.of(200L));
            inOrder.verify(examPartRepository).deleteById(20L);

            assertThat(p1.getOrderIndex()).isEqualTo(1);
            assertThat(p3.getOrderIndex()).isEqualTo(2);
            assertThat(exam.getDuration()).isEqualTo(40);
            assertThat(exam.getTotalQuestion()).isEqualTo(3L);
            // 800 / 3 = 266.67 (làm tròn 2 chữ số)
            assertThat(List.of(q1, q2, q3)).extracting(Question::getScoreWeight).containsOnly(266.67);
            verify(examRepository).save(exam);
        }

        @Test
        @DisplayName("Xóa câu hỏi thuộc bài thi khác -> QUESTION_NOT_IN_EXAM")
        void deleteQuestion_otherExam() {
            Exam other = exam("BJT");
            other.setId(2L);
            Question question = question(100L, part(10L, 1, 30, other), 800);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(question));

            assertThatThrownBy(() -> examService.deleteQuestionForAdmin(examPublicId, 100L))
                    .satisfies(e -> assertThat(errorOf(e)).isEqualTo(ErrorCode.QUESTION_NOT_IN_EXAM));
            verify(questionRepository, never()).deleteByIds(anyList());
        }

        @Test
        @DisplayName("Xóa câu hỏi thành công: trọng số các câu còn lại chia đều lại")
        void deleteQuestion_success() {
            ExamPart p1 = part(10L, 1, 30, exam);
            Question deleted = question(100L, p1, 400);
            Question remain = question(101L, p1, 400);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(deleted));
            when(examPartRepository.findByExamIdOrderByOrderIndexAsc(1L)).thenReturn(List.of(p1));
            when(questionRepository.findAllByExamId(1L)).thenReturn(List.of(remain));
            stubAdminDetail();

            examService.deleteQuestionForAdmin(examPublicId, 100L);

            verify(questionRepository).deleteByIds(eq(List.of(100L)));
            assertThat(remain.getScoreWeight()).isEqualTo(800.0);
            assertThat(exam.getTotalQuestion()).isEqualTo(1L);
        }
    }
}
