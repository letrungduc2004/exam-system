package com.example.exam_system.features.flashcard.service;

import com.example.exam_system.common.enums.AttemptStatus;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.features.exam.dto.response.OptionFieldResponse;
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
import com.example.exam_system.features.flashcard.dto.request.AddCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.AddWrongCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.request.AnswerCardQuestionRequest;
import com.example.exam_system.features.flashcard.dto.response.AnswerCardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.CardQuestionReviewResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetQuestionsResponse;
import com.example.exam_system.features.flashcard.dto.request.CreateQuestionCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.AddWrongCardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.CardQuestionResponse;
import com.example.exam_system.features.flashcard.dto.response.MyCardSetResponse;
import com.example.exam_system.features.flashcard.entity.CardQuestion;
import com.example.exam_system.features.flashcard.repository.CardQuestionRepository;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.flashcard.dto.request.CardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.request.UpdateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.CardItemResponse;
import com.example.exam_system.features.flashcard.dto.response.CardItemDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetDetailResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetInfoResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetResponse;
import com.example.exam_system.features.flashcard.entity.CardItem;
import com.example.exam_system.features.flashcard.entity.CardSet;
import com.example.exam_system.features.flashcard.mapper.CardItemMapping;
import com.example.exam_system.features.flashcard.mapper.CardSetMapping;
import com.example.exam_system.features.flashcard.repository.CardSetRepository;
import com.example.exam_system.features.flashcard.repository.CardItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FlashCardService {
    private static final int MAX_CARD_SET_PAGE_SIZE = 15;
    private static final String REVIEW_MODE_ALL = "all";
    private static final String REVIEW_MODE_UNMASTERED = "unmastered";

    private final CardSetRepository cardSetRepository;
    private final CardItemRepository cardItemRepository;
    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final CardSetMapping cardSetMapping;
    private final CardItemMapping cardItemMapping;
    private final CardQuestionRepository cardQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final OptionRepository optionRepository;
    private final ExplanationRepository explanationRepository;

    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_CREATE')")
    public void createCard(CreateCardSetRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        User user = userService.findByEmail(authentication.getName());
        CardSet cardSet = cardSetMapping.toCardSet(request);
        cardSet.setUser(user);

        boolean isAdmin = authenticationService.getRole(user)
                .stream()
                .anyMatch(role -> role.contains("ADMIN"));
        if (isAdmin) {
            cardSet.setType("he_thong");
        } else {
            cardSet.setType("ca_nhan");
        }
        cardSetRepository.save(cardSet);
        List<CardItem> cardItems = new ArrayList<>();
        for (CreateCardItemRequest cardItem : request.getCardItem()) {
            CardItem item = cardItemMapping.toCardItem(cardItem);
            item.setCardSet(cardSet);
            cardItems.add(item);
        }
        cardItemRepository.saveAll(cardItems);
    }

    // Lấy danh sách CardSet, hiển thị theo userId và type = "he_thong"
    public List<CardSetResponse> getCardSet(String type) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<CardSetResponse> cardSet = null;
        // Nếu chưa login thì hiển bộ thẻ hệ thống
        if (type != null && type.isEmpty()) {
            type = null;
        }
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            cardSet = cardSetRepository.getCardSetNotToken();
        } else {
            // Nếu login rồi thì hiển thị cả 2
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            cardSet = cardSetRepository.getCardSet(user.getId(), type);
        }
        return cardSet;
    }


    // Lấy danh sách CardItem, hiển thị theo publicCardSetId
    // Chỉ khi đăng nhập mới được làm
    public List<CardItemResponse> getCardItem(UUID publicCardSetId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByEmail(authentication.getName());
        // Kiểm tra nếu người dùng cố tình làm không phải do mình tạo hay hệ thống thì báo lỗi
        // Card hệ thống
        CardSet cardSet = cardSetRepository.findByPublicId(publicCardSetId)
                .orElseThrow(() -> new AppException(ErrorCode.FLASHCARD_NOT_FOUND));
        if (!cardSet.getType().equals("he_thong")) {
            Long checkCardValid = cardSetRepository.countCardSet(user.getId(), cardSet.getId());
            if (checkCardValid > 0) {
                throw new AppException(ErrorCode.FLASHCARD_INVALID);
            }
        }
        List<CardItemResponse> item = cardItemRepository.getCardItem(cardSet.getId());
        return item;
    }
    // Lấy thông tin CardSet hệ thống (type = "he_thong") kèm số thẻ bên trong
    // Chỉ khi đăng nhập mới được xem, mỗi trang tối đa 15 bộ thẻ
    public Page<CardSetInfoResponse> getCardSetInfo(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        // Chặn client truyền size lớn hơn 15
        if (pageable.getPageSize() > MAX_CARD_SET_PAGE_SIZE) {
            pageable = PageRequest.of(pageable.getPageNumber(), MAX_CARD_SET_PAGE_SIZE, pageable.getSort());
        }
        Page<CardSetInfoResponse> cardSet = cardSetRepository.getCardSetInfo(pageable);
        return new PageImpl<>(cardSet.getContent(), cardSet.getPageable(), cardSet.getTotalElements());
    }


    // Lấy chi tiết CardSet hệ thống (type = "he_thong") kèm danh sách CardItem, hiển thị theo publicCardSetId
    // Chỉ khi đăng nhập mới được xem, bộ thẻ cá nhân trả về không tìm thấy
    public CardSetDetailResponse getCardSetDetail(UUID publicCardSetId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        CardSet cardSet = cardSetRepository.findByPublicIdAndType(publicCardSetId, "he_thong")
                .orElseThrow(() -> new AppException(ErrorCode.FLASHCARD_NOT_FOUND));
        List<CardItemDetailResponse> itemList = cardItemRepository.getCardItemDetail(cardSet.getId());
        CardSetDetailResponse detail = CardSetDetailResponse.builder()
                .publicCardSetId(cardSet.getPublicId())
                .name(cardSet.getName())
                .level(cardSet.getLevel())
                .type(cardSet.getType())
                .description(cardSet.getDescription())
                .itemList(itemList)
                .build();
        return detail;
    }


    // Cập nhật CardSet (name, level, description) và các CardItem đã có bên trong
    // Chỉ cập nhật, không tạo mới hay xóa thẻ. Chỉ chủ bộ thẻ mới được cập nhật
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_UPDATE')")
    public CardSetDetailResponse updateCardSet(UpdateCardSetRequest request) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedCardSet(user, request.getPublicCardSetId());
        cardSetMapping.updateCardSet(cardSet, request);
        cardSetRepository.save(cardSet);

        if (request.getItemList() != null) {
            List<CardItem> cardItems = new ArrayList<>();
            for (CardItemRequest itemRequest : request.getItemList()) {
                // Thẻ phải thuộc đúng bộ thẻ đang cập nhật
                CardItem item = cardItemRepository.findByPublicIdAndCardSet_Id(itemRequest.getCardItemPublicId(), cardSet.getId())
                        .orElseThrow(() -> new AppException(ErrorCode.CARD_ITEM_NOT_FOUND));
                cardItemMapping.updateCardItem(item, itemRequest);
                cardItems.add(item);
            }
            cardItemRepository.saveAll(cardItems);
        }

        List<CardItemDetailResponse> itemList = cardItemRepository.getCardItemDetail(cardSet.getId());
        CardSetDetailResponse detail = CardSetDetailResponse.builder()
                .publicCardSetId(cardSet.getPublicId())
                .name(cardSet.getName())
                .level(cardSet.getLevel())
                .type(cardSet.getType())
                .description(cardSet.getDescription())
                .itemList(itemList)
                .build();
        return detail;
    }


    // Thêm 1 CardItem vào bộ thẻ, chỉ chủ bộ thẻ mới được thêm
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_CREATE')")
    public CardItemDetailResponse createCardItem(UUID publicCardSetId, CreateCardItemRequest request) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedCardSet(user, publicCardSetId);
        // Bộ thẻ câu hỏi không chứa thẻ từ vựng
        if (cardSet.isQuestionKind()) {
            throw new AppException(ErrorCode.CARD_SET_KIND_INVALID);
        }
        CardItem item = cardItemMapping.toCardItem(request);
        item.setCardSet(cardSet);
        cardItemRepository.save(item);
        return toCardItemDetail(item);
    }


    // Cập nhật 1 CardItem theo cardItemPublicId, chỉ chủ bộ thẻ mới được sửa
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_UPDATE')")
    public CardItemDetailResponse updateCardItem(CardItemRequest request) {
        User user = getCurrentUser();
        CardItem item = getOwnedCardItem(user, request.getCardItemPublicId());
        cardItemMapping.updateCardItem(item, request);
        cardItemRepository.save(item);
        return toCardItemDetail(item);
    }


    // Xóa 1 CardItem theo cardItemPublicId, chỉ chủ bộ thẻ mới được xóa
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_DELETE')")
    public void deleteCardItem(UUID cardItemPublicId) {
        User user = getCurrentUser();
        CardItem item = getOwnedCardItem(user, cardItemPublicId);
        cardItemRepository.delete(item);
    }

    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_DELETE')")
    public void deleteCardSet(UUID publicCardSetId) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedCardSet(user, publicCardSetId);
        // Xóa các thẻ trước để không vướng khóa ngoại card_set_id
        cardItemRepository.deleteByCardSetId(cardSet.getId());
        cardQuestionRepository.deleteByCardSetId(cardSet.getId());
        cardSetRepository.delete(cardSet);
    }


    // ===================== THẺ CÂU HỎI (kind = QUESTION) =====================

    // Bộ thẻ của chính người dùng, lọc theo kind (VOCAB | QUESTION | null = tất cả)
    // Truyền questionId -> đánh dấu containsQuestion cho các bộ đã có câu hỏi này
    public List<MyCardSetResponse> getMyCardSet(String kind, Long questionId) {
        User user = getCurrentUser();
        String kindFilter = null;
        if (kind != null && !kind.isBlank()) {
            kindFilter = normalizeKind(kind);
        }
        List<MyCardSetResponse> cardSets = cardSetRepository.getMyCardSet(user.getId(), kindFilter);
        if (questionId != null) {
            List<UUID> containing = cardQuestionRepository.findCardSetPublicIdsContainingQuestion(user.getId(), questionId);
            for (MyCardSetResponse cardSet : cardSets) {
                cardSet.setContainsQuestion(containing.contains(cardSet.getPublicCardSetId()));
            }
        }
        return cardSets;
    }

    // Tạo bộ thẻ câu hỏi rỗng của người dùng
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_QUESTION_CREATE')")
    public MyCardSetResponse createQuestionCardSet(CreateQuestionCardSetRequest request) {
        User user = getCurrentUser();
        CardSet cardSet = new CardSet();
        cardSet.setName(request.getName().trim());
        cardSet.setLevel(request.getLevel());
        cardSet.setDescription(request.getDescription());
        cardSet.setKind(CardSet.KIND_QUESTION);
        cardSet.setType("ca_nhan");
        cardSet.setUser(user);
        cardSetRepository.save(cardSet);
        return MyCardSetResponse.builder()
                .publicCardSetId(cardSet.getPublicId())
                .name(cardSet.getName())
                .level(cardSet.getLevel())
                .kind(cardSet.getKind())
                .description(cardSet.getDescription())
                .totalCard(0L)
                .containsQuestion(false)
                .build();
    }

    // Lưu 1 câu hỏi của lượt thi (đã nộp, của chính người dùng) vào bộ thẻ câu hỏi
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_QUESTION_CREATE')")
    public CardQuestionResponse addQuestionToCardSet(UUID publicCardSetId, AddCardQuestionRequest request) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedQuestionCardSet(user, publicCardSetId);
        ExamAttempt attempt = getOwnedSubmittedAttempt(user, request.getPublicAttemptId());

        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new AppException(ErrorCode.QUESTION_NOT_FOUND));
        // Câu hỏi phải thuộc bài thi của lượt thi
        if (!question.getExamPart().getExam().getId().equals(attempt.getExam().getId())) {
            throw new AppException(ErrorCode.QUESTION_NOT_VALID);
        }
        if (cardQuestionRepository.existsByCardSet_IdAndQuestion_Id(cardSet.getId(), question.getId())) {
            throw new AppException(ErrorCode.CARD_QUESTION_DUPLICATED);
        }

        // Ghi lại đáp án đã chọn lúc thi (null nếu bỏ trống)
        Long selectedOptionId = null;
        List<StudentAnswer> answers = studentAnswerRepository.getAllQuestionAnswer(attempt.getId(), List.of(question.getId()));
        for (StudentAnswer answer : answers) {
            if (answer.getSelectedOption() != null) {
                selectedOptionId = answer.getSelectedOption().getId();
            }
        }

        CardQuestion cardQuestion = buildCardQuestion(cardSet, question, attempt.getPublicId(), selectedOptionId);
        cardQuestionRepository.save(cardQuestion);
        return toCardQuestionResponse(cardQuestion);
    }

    // Lưu toàn bộ câu sai / bỏ trống của lượt thi vào bộ thẻ câu hỏi, câu đã có thì bỏ qua
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_QUESTION_CREATE')")
    public AddWrongCardQuestionResponse addWrongQuestionsToCardSet(UUID publicCardSetId, AddWrongCardQuestionRequest request) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedQuestionCardSet(user, publicCardSetId);
        ExamAttempt attempt = getOwnedSubmittedAttempt(user, request.getPublicAttemptId());

        // questionId -> đáp án đã chọn
        Map<Long, Option> selectedByQuestion = new HashMap<>();
        List<StudentAnswer> answers = studentAnswerRepository.getAllQuestionBJT(attempt.getId());
        for (StudentAnswer answer : answers) {
            selectedByQuestion.put(answer.getQuestion().getId(), answer.getSelectedOption());
        }
        Set<Long> existedQuestionIds = new HashSet<>(cardQuestionRepository.findQuestionIdsByCardSetId(cardSet.getId()));

        int added = 0;
        int skipped = 0;
        List<CardQuestion> newCards = new ArrayList<>();
        List<Question> questions = questionRepository.findAllByExamId(attempt.getExam().getId());
        for (Question question : questions) {
            Option selected = selectedByQuestion.get(question.getId());
            boolean isCorrect = selected != null && Boolean.TRUE.equals(selected.getIsCorrect());
            if (isCorrect) {
                continue;
            }
            if (existedQuestionIds.contains(question.getId())) {
                skipped++;
                continue;
            }
            Long selectedOptionId = selected == null ? null : selected.getId();
            newCards.add(buildCardQuestion(cardSet, question, attempt.getPublicId(), selectedOptionId));
            added++;
        }
        cardQuestionRepository.saveAll(newCards);

        return AddWrongCardQuestionResponse.builder()
                .publicCardSetId(cardSet.getPublicId())
                .added(added)
                .skipped(skipped)
                .build();
    }

    // Gỡ 1 câu hỏi khỏi bộ thẻ câu hỏi
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_QUESTION_DELETE')")
    public void removeQuestionFromCardSet(UUID publicCardSetId, Long questionId) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedQuestionCardSet(user, publicCardSetId);
        CardQuestion cardQuestion = cardQuestionRepository.findByCardSet_IdAndQuestion_Id(cardSet.getId(), questionId)
                .orElseThrow(() -> new AppException(ErrorCode.CARD_QUESTION_NOT_FOUND));
        cardQuestionRepository.delete(cardQuestion);
    }

    // Lấy câu hỏi để ôn: mode = all (mặc định) | unmastered (chỉ câu chưa thuộc)
    // Không trả về đáp án đúng, đáp án được chấm ở answerCardQuestion
    @Transactional(readOnly = true)
    public CardSetQuestionsResponse getCardSetQuestions(UUID publicCardSetId, String mode) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedQuestionCardSet(user, publicCardSetId);
        String reviewMode = normalizeReviewMode(mode);

        List<CardQuestion> cardQuestions = cardQuestionRepository.findReviewByCardSetId(cardSet.getId());
        int masteredCount = 0;
        List<CardQuestion> selected = new ArrayList<>();
        List<Long> questionIds = new ArrayList<>();
        for (CardQuestion cardQuestion : cardQuestions) {
            boolean mastered = Boolean.TRUE.equals(cardQuestion.getMastered());
            if (mastered) {
                masteredCount++;
            }
            if (REVIEW_MODE_UNMASTERED.equals(reviewMode) && mastered) {
                continue;
            }
            selected.add(cardQuestion);
            questionIds.add(cardQuestion.getQuestion().getId());
        }

        // questionId -> danh sách đáp án (không có isCorrect)
        Map<Long, List<OptionFieldResponse>> optionsByQuestion = new HashMap<>();
        if (!questionIds.isEmpty()) {
            List<OptionFieldResponse> options = optionRepository.getOptionByQuestionId(questionIds);
            for (OptionFieldResponse option : options) {
                List<OptionFieldResponse> list = optionsByQuestion.get(option.getQuestionId());
                if (list == null) {
                    list = new ArrayList<>();
                    optionsByQuestion.put(option.getQuestionId(), list);
                }
                list.add(option);
            }
        }

        List<CardQuestionReviewResponse> items = new ArrayList<>();
        for (CardQuestion cardQuestion : selected) {
            Question question = cardQuestion.getQuestion();
            List<OptionFieldResponse> options = optionsByQuestion.get(question.getId());
            items.add(CardQuestionReviewResponse.builder()
                    .publicCardQuestionId(cardQuestion.getPublicId())
                    .questionId(question.getId())
                    .content(question.getContent())
                    .imageUrl(question.getImageUrl())
                    .partName(question.getExamPart().getName())
                    .examTitle(question.getExamPart().getExam().getTitle())
                    .options(options == null ? new ArrayList<>() : options)
                    .correctCount(cardQuestion.getCorrectCount())
                    .wrongCount(cardQuestion.getWrongCount())
                    .lastResult(cardQuestion.getLastResult())
                    .mastered(cardQuestion.getMastered())
                    .lastReviewedAt(cardQuestion.getLastReviewedAt())
                    .build());
        }

        return CardSetQuestionsResponse.builder()
                .publicCardSetId(cardSet.getPublicId())
                .name(cardSet.getName())
                .level(cardSet.getLevel())
                .description(cardSet.getDescription())
                .mode(reviewMode)
                .total(cardQuestions.size())
                .masteredCount(masteredCount)
                .items(items)
                .build();
    }

    // Chấm 1 thẻ câu hỏi và cập nhật thống kê ôn tập
    // Đúng 2 lần liên tiếp -> mastered; sai -> bỏ mastered
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('FLASHCARD_QUESTION_ANSWER')")
    public AnswerCardQuestionResponse answerCardQuestion(UUID publicCardQuestionId, AnswerCardQuestionRequest request) {
        User user = getCurrentUser();
        if (publicCardQuestionId == null) {
            throw new AppException(ErrorCode.CARD_QUESTION_NOT_FOUND);
        }
        CardQuestion cardQuestion = cardQuestionRepository.findWithCardSetByPublicId(publicCardQuestionId)
                .orElseThrow(() -> new AppException(ErrorCode.CARD_QUESTION_NOT_FOUND));
        CardSet cardSet = cardQuestion.getCardSet();
        if (cardSet.getUser() == null || !cardSet.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.FLASHCARD_INVALID);
        }

        Option selectedOption = null;
        Long correctOptionId = null;
        for (Option option : cardQuestion.getQuestion().getOptions()) {
            if (option.getId().equals(request.getOptionId())) {
                selectedOption = option;
            }
            if (Boolean.TRUE.equals(option.getIsCorrect())) {
                correctOptionId = option.getId();
            }
        }
        if (selectedOption == null) {
            throw new AppException(ErrorCode.OPTION_NOT_IN_EXAM);
        }

        boolean correct = Boolean.TRUE.equals(selectedOption.getIsCorrect());
        if (correct) {
            cardQuestion.setCorrectCount(safeCount(cardQuestion.getCorrectCount()) + 1);
            // Lần trước cũng đúng -> đã thuộc
            if (Boolean.TRUE.equals(cardQuestion.getLastResult())) {
                cardQuestion.setMastered(true);
            }
        } else {
            cardQuestion.setWrongCount(safeCount(cardQuestion.getWrongCount()) + 1);
            cardQuestion.setMastered(false);
        }
        cardQuestion.setLastResult(correct);
        cardQuestion.setLastReviewedAt(LocalDateTime.now());
        cardQuestionRepository.save(cardQuestion);

        String explanation = null;
        List<Explanation> explanations = explanationRepository.findByQuestionIdIn(List.of(cardQuestion.getQuestion().getId()));
        for (Explanation item : explanations) {
            explanation = item.getExplanation();
        }

        return AnswerCardQuestionResponse.builder()
                .publicCardQuestionId(cardQuestion.getPublicId())
                .correct(correct)
                .selectedOptionId(selectedOption.getId())
                .correctOptionId(correctOptionId)
                .explanation(explanation)
                .correctCount(cardQuestion.getCorrectCount())
                .wrongCount(cardQuestion.getWrongCount())
                .mastered(cardQuestion.getMastered())
                .build();
    }

    private String normalizeReviewMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return REVIEW_MODE_ALL;
        }
        String value = mode.trim().toLowerCase();
        if (!REVIEW_MODE_ALL.equals(value) && !REVIEW_MODE_UNMASTERED.equals(value)) {
            throw new AppException(ErrorCode.CARD_QUESTION_MODE_INVALID);
        }
        return value;
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : value;
    }

    private String normalizeKind(String kind) {
        String value = kind.trim().toUpperCase();
        if (!CardSet.KIND_VOCAB.equals(value) && !CardSet.KIND_QUESTION.equals(value)) {
            throw new AppException(ErrorCode.CARD_SET_KIND_INVALID);
        }
        return value;
    }

    // Bộ thẻ phải của người dùng và là bộ thẻ câu hỏi
    private CardSet getOwnedQuestionCardSet(User user, UUID publicCardSetId) {
        CardSet cardSet = getOwnedCardSet(user, publicCardSetId);
        if (!cardSet.isQuestionKind()) {
            throw new AppException(ErrorCode.CARD_SET_KIND_INVALID);
        }
        return cardSet;
    }

    // Lượt thi phải của người dùng và đã nộp (tránh lưu câu hỏi để xem đáp án khi đang thi)
    private ExamAttempt getOwnedSubmittedAttempt(User user, UUID publicAttemptId) {
        ExamAttempt attempt = examAttemptRepository.findByPublicId(publicAttemptId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND));
        if (attempt.getUser() == null || !attempt.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.EXAM_ATTEMPT_NOT_FOUND);
        }
        if (!AttemptStatus.SUBMITTED.name().equals(attempt.getStatus())) {
            throw new AppException(ErrorCode.EXAM_ATTEMPT_NOT_SUBMITTED);
        }
        return attempt;
    }

    private CardQuestion buildCardQuestion(CardSet cardSet, Question question, UUID sourceAttemptId, Long selectedOptionId) {
        CardQuestion cardQuestion = new CardQuestion();
        cardQuestion.setCardSet(cardSet);
        cardQuestion.setQuestion(question);
        cardQuestion.setSourceAttemptId(sourceAttemptId);
        cardQuestion.setWrongOptionId(selectedOptionId);
        return cardQuestion;
    }

    private CardQuestionResponse toCardQuestionResponse(CardQuestion cardQuestion) {
        return CardQuestionResponse.builder()
                .publicCardQuestionId(cardQuestion.getPublicId())
                .publicCardSetId(cardQuestion.getCardSet().getPublicId())
                .questionId(cardQuestion.getQuestion().getId())
                .createdAt(cardQuestion.getCreatedAt())
                .build();
    }


    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return userService.findByEmail(authentication.getName());
    }

    // Lấy CardSet và kiểm tra người dùng có phải chủ bộ thẻ không
    private CardSet getOwnedCardSet(User user, UUID publicCardSetId) {
        if (publicCardSetId == null) {
            throw new AppException(ErrorCode.FLASHCARD_NOT_FOUND);
        }
        CardSet cardSet = cardSetRepository.findByPublicId(publicCardSetId)
                .orElseThrow(() -> new AppException(ErrorCode.FLASHCARD_NOT_FOUND));
        Long checkCardValid = cardSetRepository.countCardSet(user.getId(), cardSet.getId());
        if (checkCardValid > 0) {
            throw new AppException(ErrorCode.FLASHCARD_INVALID);
        }
        return cardSet;
    }

    // Lấy CardItem và kiểm tra người dùng có phải chủ bộ thẻ chứa thẻ đó không
    private CardItem getOwnedCardItem(User user, UUID cardItemPublicId) {
        if (cardItemPublicId == null) {
            throw new AppException(ErrorCode.CARD_ITEM_NOT_FOUND);
        }
        CardItem item = cardItemRepository.findByPublicId(cardItemPublicId)
                .orElseThrow(() -> new AppException(ErrorCode.CARD_ITEM_NOT_FOUND));
        Long checkCardValid = cardSetRepository.countCardSet(user.getId(), item.getCardSet().getId());
        if (checkCardValid > 0) {
            throw new AppException(ErrorCode.FLASHCARD_INVALID);
        }
        return item;
    }

    private CardItemDetailResponse toCardItemDetail(CardItem item) {
        return new CardItemDetailResponse(item.getPublicId(), item.getWord(), item.getHiragana(),
                item.getMeaning(), item.getType());
    }
}
