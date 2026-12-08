package com.example.exam_system.features.exam.service;

import com.example.exam_system.common.enums.ExamType;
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
import com.example.exam_system.features.exam.repository.projection.ExamDetailProjection;
import com.example.exam_system.features.exam.repository.projection.ExamProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.data.domain.PageRequest.of;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExamService {
    private final ExamRepository examRepository;
    private final UserService userService;
    private final ExamPartRepository examPartRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final ExamCommentRepository examCommentRepository;
    private final ExplanationRepository explanationRepository;
    private final ExamMapping examMapping;
    private final ExamDetailMapping examDetailMapping;
    private final ExamUpdateMapping examUpdateMapping;

    @Transactional(readOnly = true)
    public Page<ExamResponse> getExam(List<String> examType, List<Integer> difficulty, List<String> level,
                                      Double priceFrom, Double priceTo, Pageable pageable) {
        // Kiểm tra trường hợp có examType nhưng value empty
        if (examType != null && examType.isEmpty()) {
            examType = null;
        }
        if (difficulty != null && difficulty.isEmpty()) {
            difficulty = null;
        }
        if (level != null && level.isEmpty()) {
            level = null;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Page<ExamProjection> exam = null;
        List<ExamResponse> examConvert = new ArrayList<>();
        // Nếu User chưa đăng nhập hiển thị thông tin khóa học kèm giá
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            exam = examRepository.getExamNoToken(examType, difficulty,
                    level, priceFrom, priceTo, pageable);
        } else {
            // Nếu User  đăng nhập hiển thị thông tin khóa học đã thanh toán
            User user = userService.findByEmail(authentication.getName());
            exam = examRepository.getExam(user.getId(), examType, difficulty,
                    level, priceFrom, priceTo, pageable);
        }
        for (ExamProjection ex : exam.getContent()) {
            ExamResponse toMapping = examMapping.toExamResponse(ex);
            examConvert.add(toMapping);
        }
        return new PageImpl<>(examConvert, exam.getPageable(), exam.getTotalElements());
    }

    // SỬAAAAAAAAA
    // @Transactional
    // public ExamResponse createExam(ExamRequest request) {
    // boolean existingExam = examRepository.existsByTitle(request.getTitle());
    // if (existingExam) {
    // throw new AppException(ErrorCode.EXAM_NOT_FOUND);
    // }
    // Exam examConvert = examMapping.toExam(request);
    // examConvert.setCreatedAt(LocalDateTime.now());
    // examConvert.setUserCount(0L);
    // examConvert.setStart(5.0);
    // examRepository.save(examConvert);
    // return examMapping.toExamResponse(examConvert);
    // }
    //
    // @Transactional(rollbackFor = Exception.class)
    // public ExamResponse updateExam(UUID publicExamId, ExamRequest request) {
    // Exam existingExam = examRepository.findByPublicId(publicExamId)
    // .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));
    // examMapping.toUpdateExam(existingExam, request);
    // examRepository.save(existingExam);
    // return examMapping.toExamResponse(existingExam);
    // }

    // @Transactional(rollbackFor = Exception.class)
    // public ExamResponse deleteExam(UUID publicExamId) {
    // Exam existingExam = examRepository.findByPublicId(publicExamId)
    // .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));
    //
    // examRepository.deleteById(existingExam.getId());
    // return examMapping.toExamResponse(existingExam);
    // }

    public ExamFieldResponse getQuestionTest(UUID publicExamId, List<Long> idCurrentPart) {
        // Tư tưởng: Lấy toàn bộ câu hỏi trong bài thi
        // 1 Query lấy ra thông tin bài thi
        // 1 Query lấy ra Part - 1 Query Question + Option tương ứng mỗi Part
        // Mapping lần lượt Part - Question tương ứng

        ExamFieldResponse exam = examRepository.getExamForAttempt(publicExamId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));
        List<PartFieldResponse> examPart = examPartRepository.getAllExamPart(idCurrentPart);
        List<QuestionFieldResponse> question = questionRepository.getQuestionByPartId(idCurrentPart);
        List<Long> questionId = question.stream()
                .map(queId -> queId.getQuestionId())
                .collect(Collectors.toList());
        List<OptionFieldResponse> option = optionRepository.getOptionByQuestionId(questionId);

        // Mapping Option vào Question: questionId, List<Option>
        Map<Long, List<OptionFieldResponse>> mappingOption = new HashMap<>();
        for (OptionFieldResponse optionReponse : option) {
            Long quesId = optionReponse.getQuestionId();
            List<OptionFieldResponse> opt = mappingOption.get(quesId);
            if (Objects.isNull(opt)) {
                opt = new ArrayList<>();
                opt.add(optionReponse);
                mappingOption.put(quesId, opt);
            } else {
                opt.add(optionReponse);
            }
        }
        for (QuestionFieldResponse questionResponse : question) {
            Long queId = questionResponse.getQuestionId();
            List<OptionFieldResponse> op = mappingOption.get(queId);
            questionResponse.setOptionList(op);
        }
        // Mapping Question vào Part: partId, list<question>
        Map<Long, List<QuestionFieldResponse>> mappingPart = new HashMap<>();
        for (QuestionFieldResponse questionResponse : question) {
            Long paId = questionResponse.getPartId();
            List<QuestionFieldResponse> ques = mappingPart.get(paId);
            if (Objects.isNull(ques)) {
                ques = new ArrayList<>();
                ques.add(questionResponse);
                mappingPart.put(paId, ques);
            } else {
                ques.add(questionResponse);
            }
        }

        for (PartFieldResponse examPartResponse : examPart) {
            Long partId = examPartResponse.getPartId();
            List<QuestionFieldResponse> que = mappingPart.get(partId);
            examPartResponse.setQuestionList(que);
        }
        exam.setMultiPart(false);
        if (exam.getExamType().equals(ExamType.JLPT.name())) {
            exam.setMultiPart(true);
        }
        exam.setPartList(examPart);
        return exam;
    }

    @Transactional(readOnly = true)
    public ExamDetailResponse getExamDetailInformation(UUID publicExamId) {
        // Lấy thông tin User hiện tại
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByEmail(authentication.getName());

        ExamDetailProjection examProjection = examRepository.findByExamDetail(user.getId(), publicExamId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));

        ExamDetailResponse examDetail = examDetailMapping.toExamDetailResponse(examProjection);

        // Lấy ra thông tin part trong bài thi
        examDetail.setParts(examPartRepository.getExamPartSummariesByPublicId(publicExamId));

        // Lấy ra các bài thi liên quan
        List<ExamProjection> relatedExamProjections = examRepository.getRandomRelatedExams(user.getId(), publicExamId,
                of(0, 3));

        List<ExamResponse> relatedExams = new ArrayList<>();
        for (ExamProjection ex : relatedExamProjections) {
            ExamResponse toMapping = examMapping.toExamResponse(ex);
            relatedExams.add(toMapping);
        }
        examDetail.setRelatedExams(relatedExams);

        // Lấy ra danh sách đánh giá của người dùng
        examDetail.setComment(examCommentRepository.getCommentsByExamPublicId(publicExamId));
        return examDetail;
    }

    @Transactional(readOnly = true)
    public ExamHistoryResponse getExamHistoryInformation(UUID publicExamId) {
        // Tư tưởng: lấy ra thông tin bài thi
        // Lấy ra thông tin part trong bài thi
        // Lấy ra các câu hỏi trong bài thi (isExplaining)
        // Lấy ra đáp án trong bài thi (isCorrect)
        ExamHistoryResponse exam = examRepository.getExamForHistory(publicExamId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));

        // Lấy ra thông tin part trong bài thi
        List<PartHistoryResponse> part = examPartRepository.getPartHistory(exam.getPublicExamId());
        List<Long> partIdList = part.stream().map(x -> x.getPartId()).collect(Collectors.toList());

        // Lấy ra các câu hỏi trong bài thi
        List<QuestionHistoryResponse> question = questionRepository.getQuestionForHistory(partIdList);
        List<Long> quesIdList = question.stream().map(x -> x.getQuestionId()).collect(Collectors.toList());

        // Lấy ra các đáp án tương ứng trong bài thi
        List<OptionHistoryResponse> option = optionRepository.getOptionForHistory(quesIdList);

        // Mapping Option vào Question => Map<questionId, List<Option>>
        Map<Long, List<OptionHistoryResponse>> optionMap = new HashMap<>();
        for (OptionHistoryResponse response : option) {
            Long quesId = response.getQuestionId();
            List<OptionHistoryResponse> value = optionMap.get(quesId);
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
                value.add(response);
                optionMap.put(quesId, value);
            } else {
                value.add(response);
            }
        }

        for (QuestionHistoryResponse response : question) {
            Long quesId = response.getQuestionId();
            List<OptionHistoryResponse> value = optionMap.get(quesId);
            response.setOptionList(value);
        }

        // Mapping Question vào Part => Map<partId, List<QuestionHistoryResponse>>
        Map<Long, List<QuestionHistoryResponse>> questionMap = new HashMap<>();
        for (QuestionHistoryResponse response : question) {
            Long partId = response.getPartId();
            List<QuestionHistoryResponse> value = questionMap.get(partId);
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
                value.add(response);
                questionMap.put(partId, value);
            } else {
                value.add(response);
            }
        }

        for (PartHistoryResponse response : part) {
            Long partId = response.getPartId();
            List<QuestionHistoryResponse> value = questionMap.get(partId);
            response.setQuestion(value);
        }

        exam.setPart(part);
        // Lấy ra danh sách đánh giá của người dùng
        return exam;
    }

    // ADMIN: Danh sách bài thi (tên, cấp độ, thời gian, số phần thi, tổng câu hỏi)
    @Transactional(readOnly = true)
    public Page<AdminExamResponse> getExamForAdmin(Pageable pageable) {
        return examRepository.getExamForAdmin(pageable);
    }

    // ADMIN: Chi tiết bài thi (màn hình cập nhật)
    @Transactional(readOnly = true)
    public AdminExamDetailResponse getExamDetailForAdmin(UUID publicExamId) {
        // Tư tưởng: query riêng từng entity rồi mapping lại
        // 1 Query thông tin bài thi - 1 Query Part - 1 Query Question
        // 1 Query Option - 1 Query Explanation
        AdminExamDetailResponse exam = examRepository.getExamDetailForAdmin(publicExamId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));

        // Lấy ra các phần thi
        List<AdminPartResponse> part = examPartRepository.getPartForAdmin(publicExamId);
        exam.setParts(part);
        if (part.isEmpty()) {
            return exam;
        }
        List<Long> partIdList = new ArrayList<>();
        for (AdminPartResponse response : part) {
            partIdList.add(response.getPartId());
        }

        // Lấy ra các câu hỏi trong các phần thi
        List<AdminQuestionResponse> question = questionRepository.getQuestionForAdmin(partIdList);
        List<Long> quesIdList = new ArrayList<>();
        for (AdminQuestionResponse response : question) {
            quesIdList.add(response.getQuestionId());
        }

        // Lấy ra đáp án và lời giải thích tương ứng
        List<AdminOptionResponse> option = new ArrayList<>();
        List<AdminExplanationResponse> explanation = new ArrayList<>();
        if (!quesIdList.isEmpty()) {
            option = optionRepository.getOptionForAdmin(quesIdList);
            explanation = explanationRepository.getExplanationForAdmin(quesIdList);
        }

        // Mapping Option vào Question => Map<questionId, List<Option>>
        Map<Long, List<AdminOptionResponse>> optionMap = new HashMap<>();
        for (AdminOptionResponse response : option) {
            Long quesId = response.getQuestionId();
            List<AdminOptionResponse> value = optionMap.get(quesId);
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
                optionMap.put(quesId, value);
            }
            value.add(response);
        }

        // Mapping Explanation vào Question => Map<questionId, Explanation>
        Map<Long, AdminExplanationResponse> explanationMap = new HashMap<>();
        for (AdminExplanationResponse response : explanation) {
            explanationMap.put(response.getQuestionId(), response);
        }

        for (AdminQuestionResponse response : question) {
            Long quesId = response.getQuestionId();
            List<AdminOptionResponse> value = optionMap.get(quesId);
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
            }
            response.setOptions(value);
            response.setExplanation(explanationMap.get(quesId));
        }

        // Mapping Question vào Part => Map<partId, List<Question>>
        Map<Long, List<AdminQuestionResponse>> questionMap = new HashMap<>();
        for (AdminQuestionResponse response : question) {
            Long partId = response.getPartId();
            List<AdminQuestionResponse> value = questionMap.get(partId);
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
                questionMap.put(partId, value);
            }
            value.add(response);
        }

        for (AdminPartResponse response : part) {
            List<AdminQuestionResponse> value = questionMap.get(response.getPartId());
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
            }
            response.setQuestions(value);
        }
        return exam;
    }

    // ADMIN: Cập nhật bài thi, phần thi, câu hỏi, đáp án, lời giải thích
    // Chỉ cập nhật các phần tử được gửi lên, phần tử không gửi giữ nguyên
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_UPDATE')")
    public AdminExamDetailResponse updateExamForAdmin(UUID publicExamId, UpdateExamRequest request) {
        Exam exam = existingExam(publicExamId);

        // 1. Kiểm tra loại bài thi, cấp độ (BJT luôn level = null)
        String examType = request.getExamType().trim().toUpperCase();
        String level = null;
        if (examType.equals(ExamType.JLPT.name())) {
            if (request.getLevel() == null || !JLPT_LEVEL.contains(request.getLevel().trim().toUpperCase())) {
                throw new AppException(ErrorCode.EXAM_LEVEL_INVALID);
            }
            level = request.getLevel().trim().toUpperCase();
        } else if (!examType.equals(ExamType.BJT.name())) {
            throw new AppException(ErrorCode.EXAM_TYPE_INVALID);
        }
        if (examRepository.existsByTitleAndIdNot(request.getTitle(), exam.getId())) {
            throw new AppException(ErrorCode.EXAM_EXIST);
        }

        // 2. Load toàn bộ entity của bài thi rồi đưa vào Map<id, entity>
        List<ExamPart> partList = examPartRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());
        List<Question> questionList = questionRepository.findAllByExamId(exam.getId());
        List<Option> optionList = optionRepository.findAllByExamId(exam.getId());
        List<Explanation> explanationList = explanationRepository.findAllByExamId(exam.getId());

        Map<Long, ExamPart> partMap = new HashMap<>();
        for (ExamPart part : partList) {
            partMap.put(part.getId(), part);
        }
        Map<Long, Question> questionMap = new HashMap<>();
        for (Question question : questionList) {
            questionMap.put(question.getId(), question);
        }
        Map<Long, Option> optionMap = new HashMap<>();
        Map<Long, List<Option>> optionByQuestion = new HashMap<>();
        for (Option option : optionList) {
            optionMap.put(option.getId(), option);
            Long quesId = option.getQuestion().getId();
            List<Option> value = optionByQuestion.get(quesId);
            if (Objects.isNull(value)) {
                value = new ArrayList<>();
                optionByQuestion.put(quesId, value);
            }
            value.add(option);
        }
        Map<Long, Explanation> explanationByQuestion = new HashMap<>();
        for (Explanation explanation : explanationList) {
            explanationByQuestion.put(explanation.getQuestion().getId(), explanation);
        }

        // 3. Kiểm tra trùng nội dung câu hỏi TRƯỚC khi sửa entity
        // (tránh Hibernate flush gây lỗi unique ở DB)
        List<Long> requestQuesId = new ArrayList<>();
        List<String> requestContent = new ArrayList<>();
        Set<String> contentSet = new HashSet<>();
        if (request.getParts() != null) {
            for (UpdatePartRequest partRequest : request.getParts()) {
                if (partRequest.getQuestions() == null) {
                    continue;
                }
                for (UpdateQuestionRequest quesRequest : partRequest.getQuestions()) {
                    if (!contentSet.add(quesRequest.getContent())) {
                        throw new AppException(ErrorCode.QUESTION_CONTENT_EXIST);
                    }
                    // Câu mới (questionId null) không đưa vào "not in" -> null làm điều kiện SQL luôn sai
                    if (quesRequest.getQuestionId() != null) {
                        requestQuesId.add(quesRequest.getQuestionId());
                    }
                    requestContent.add(quesRequest.getContent());
                }
            }
        }
        // Toàn câu mới -> list rỗng, thêm id không tồn tại để "not in ()" hợp lệ
        if (requestQuesId.isEmpty()) {
            requestQuesId.add(-1L);
        }
        if (!requestContent.isEmpty()
                && !questionRepository.findDuplicateContent(requestContent, requestQuesId).isEmpty()) {
            throw new AppException(ErrorCode.QUESTION_CONTENT_EXIST);
        }

        // 4. Cập nhật bài thi
        examUpdateMapping.toUpdateExam(exam, request);
        exam.setExamType(examType);
        exam.setLevel(level);

        // 5. Cập nhật phần thi -> câu hỏi -> đáp án, lời giải thích (questionId null -> tạo câu mới)
        List<Question> newQuestion = new ArrayList<>();
        List<Option> newOption = new ArrayList<>();
        List<Explanation> newExplanation = new ArrayList<>();
        if (request.getParts() != null) {
            for (UpdatePartRequest partRequest : request.getParts()) {
                ExamPart part = partMap.get(partRequest.getPartId());
                if (Objects.isNull(part)) {
                    throw new AppException(ErrorCode.PART_NOT_IN_EXAM);
                }
                examUpdateMapping.toUpdatePart(part, partRequest);
                if (partRequest.getQuestions() == null) {
                    continue;
                }
                for (UpdateQuestionRequest quesRequest : partRequest.getQuestions()) {
                    if (quesRequest.getQuestionId() == null) {
                        Question created = createQuestion(part, quesRequest, newOption, newExplanation);
                        newQuestion.add(created);
                        // Đưa vào questionList để tính totalQuestion và kiểm tra tổng trọng số
                        questionList.add(created);
                        continue;
                    }
                    Question question = questionMap.get(quesRequest.getQuestionId());
                    if (Objects.isNull(question) || !question.getExamPart().getId().equals(part.getId())) {
                        throw new AppException(ErrorCode.QUESTION_NOT_IN_EXAM);
                    }
                    examUpdateMapping.toUpdateQuestion(question, quesRequest);
                    updateOption(question, quesRequest.getOptions(), optionMap, optionByQuestion);
                    Explanation created = updateExplanation(question, quesRequest.getExplanation(), explanationByQuestion);
                    if (created != null) {
                        newExplanation.add(created);
                    }
                }
            }
        }
        // Lưu câu hỏi mới trước (khóa ngoại của đáp án, lời giải thích)
        if (!newQuestion.isEmpty()) {
            questionRepository.saveAll(newQuestion);
        }
        if (!newOption.isEmpty()) {
            optionRepository.saveAll(newOption);
        }
        if (!newExplanation.isEmpty()) {
            explanationRepository.saveAll(newExplanation);
        }

        // 6. Tính lại maxScore, totalQuestion, duration và kiểm tra tổng trọng số
        recalculateExamSummary(exam, partList, questionList);
        validateScoreWeight(exam, questionList);
        examRepository.save(exam);

        return getExamDetailForAdmin(publicExamId);
    }

    // ADMIN: Tạo bài thi kèm phần thi, câu hỏi, đáp án, lời giải thích
    // maxScore: BJT 800, JLPT 180 | totalQuestion: số câu hỏi | duration: tổng thời gian các phần thi
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_CREATE')")
    public AdminExamDetailResponse createExamForAdmin(CreateExamRequest request) {
        // 1. Kiểm tra loại bài thi, cấp độ (BJT luôn level = null)
        String examType = request.getExamType().trim().toUpperCase();
        String level = null;
        if (examType.equals(ExamType.JLPT.name())) {
            if (request.getLevel() == null || !JLPT_LEVEL.contains(request.getLevel().trim().toUpperCase())) {
                throw new AppException(ErrorCode.EXAM_LEVEL_INVALID);
            }
            level = request.getLevel().trim().toUpperCase();
        } else if (!examType.equals(ExamType.BJT.name())) {
            throw new AppException(ErrorCode.EXAM_TYPE_INVALID);
        }
        if (examRepository.existsByTitle(request.getTitle())) {
            throw new AppException(ErrorCode.EXAM_EXIST);
        }

        // 2. Kiểm tra trùng nội dung câu hỏi (trong request và với câu hỏi đã có trong DB)
        List<String> requestContent = new ArrayList<>();
        Set<String> contentSet = new HashSet<>();
        for (CreateExamPartRequest partRequest : request.getParts()) {
            if (partRequest.getQuestions() == null) {
                continue;
            }
            for (CreateQuestionRequest quesRequest : partRequest.getQuestions()) {
                if (!contentSet.add(quesRequest.getContent())) {
                    throw new AppException(ErrorCode.QUESTION_CONTENT_EXIST);
                }
                requestContent.add(quesRequest.getContent());
            }
        }
        // Bài thi mới chưa có câu hỏi -> id không tồn tại để "not in ()" hợp lệ
        List<Long> noQuestionId = new ArrayList<>();
        noQuestionId.add(-1L);
        if (!requestContent.isEmpty()
                && !questionRepository.findDuplicateContent(requestContent, noQuestionId).isEmpty()) {
            throw new AppException(ErrorCode.QUESTION_CONTENT_EXIST);
        }

        // 3. Tạo bài thi
        Exam exam = new Exam();
        exam.setTitle(request.getTitle().trim());
        exam.setExamType(examType);
        exam.setLevel(level);
        exam.setDifficulty(request.getDifficulty());
        exam.setPrice(request.getPrice());
        exam.setDiscription(request.getDiscription());
        exam.setCreatedAt(LocalDateTime.now());
        exam.setUserCount(0L);

        // 4. Tạo phần thi (theo thứ tự gửi lên) -> câu hỏi -> đáp án, lời giải thích
        List<ExamPart> partList = new ArrayList<>();
        List<Question> questionList = new ArrayList<>();
        List<Option> optionList = new ArrayList<>();
        List<Explanation> explanationList = new ArrayList<>();
        int orderIndex = 1;
        for (CreateExamPartRequest partRequest : request.getParts()) {
            ExamPart part = new ExamPart();
            part.setName(partRequest.getName().trim());
            part.setDuration(partRequest.getDuration());
            part.setOrderIndex(orderIndex);
            part.setExam(exam);
            partList.add(part);
            orderIndex++;
            if (partRequest.getQuestions() == null) {
                continue;
            }
            for (CreateQuestionRequest quesRequest : partRequest.getQuestions()) {
                questionList.add(buildQuestion(part, quesRequest, optionList, explanationList));
            }
        }

        // 5. Tính maxScore, totalQuestion, duration và kiểm tra tổng trọng số TRƯỚC khi lưu
        recalculateExamSummary(exam, partList, questionList);
        validateScoreWeight(exam, questionList);

        // 6. Lưu theo thứ tự khóa ngoại: bài thi -> phần thi -> câu hỏi -> đáp án, lời giải thích
        examRepository.save(exam);
        examPartRepository.saveAll(partList);
        if (!questionList.isEmpty()) {
            questionRepository.saveAll(questionList);
        }
        if (!optionList.isEmpty()) {
            optionRepository.saveAll(optionList);
        }
        if (!explanationList.isEmpty()) {
            explanationRepository.saveAll(explanationList);
        }

        return getExamDetailForAdmin(exam.getPublicId());
    }

    // Câu hỏi của bài thi mới: ít nhất 2 đáp án, đúng 1 đáp án đúng
    // Lời giải thích chỉ tạo khi có nội dung
    private Question buildQuestion(ExamPart part, CreateQuestionRequest request,
                                   List<Option> optionList, List<Explanation> explanationList) {
        List<CreateOptionRequest> optionRequest = request.getOptions();
        if (optionRequest == null || optionRequest.size() < 2) {
            throw new AppException(ErrorCode.QUESTION_OPTIONS_INVALID);
        }
        Question question = new Question();
        question.setContent(request.getContent());
        question.setScoreWeight(request.getScoreWeight());
        question.setExamPart(part);

        int countCorrect = 0;
        for (CreateOptionRequest optRequest : optionRequest) {
            if (Boolean.TRUE.equals(optRequest.getIsCorrect())) {
                countCorrect++;
            }
            Option option = new Option();
            option.setContent(optRequest.getContent());
            option.setIsCorrect(optRequest.getIsCorrect());
            option.setQuestion(question);
            optionList.add(option);
        }
        if (countCorrect != 1) {
            throw new AppException(ErrorCode.QUESTION_CORRECT_OPTION_INVALID);
        }

        if (request.getExplanation() != null && !request.getExplanation().isBlank()) {
            Explanation explanation = new Explanation();
            explanation.setQuestion(question);
            explanation.setExplanation(request.getExplanation());
            explanationList.add(explanation);
        }
        return question;
    }

    // ADMIN: Thêm phần thi rỗng vào cuối bài thi
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_CREATE')")
    public AdminExamDetailResponse createPartForAdmin(UUID publicExamId, CreatePartRequest request) {
        Exam exam = existingExam(publicExamId);
        List<ExamPart> partList = examPartRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());

        // orderIndex = lớn nhất + 1 -> phần thi mới nằm cuối
        int maxOrder = 0;
        for (ExamPart part : partList) {
            if (part.getOrderIndex() != null && part.getOrderIndex() > maxOrder) {
                maxOrder = part.getOrderIndex();
            }
        }
        ExamPart part = new ExamPart();
        part.setName(request.getName().trim());
        part.setDuration(request.getDuration());
        part.setOrderIndex(maxOrder + 1);
        part.setExam(exam);
        examPartRepository.save(part);
        partList.add(part);

        // Phần thi rỗng không đổi số câu, trọng số -> chỉ tính lại duration
        List<Question> questionList = questionRepository.findAllByExamId(exam.getId());
        recalculateExamSummary(exam, partList, questionList);
        examRepository.save(exam);

        return getExamDetailForAdmin(publicExamId);
    }

    // ADMIN: Xóa phần thi cùng câu hỏi, đáp án, lời giải thích bên trong
    // Không cho xóa khi bài thi đã có người làm hoặc đây là phần thi cuối cùng
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_DELETE')")
    public AdminExamDetailResponse deletePartForAdmin(UUID publicExamId, Long partId) {
        Exam exam = existingExam(publicExamId);
        if (examRepository.existsAttemptByExamId(exam.getId())) {
            throw new AppException(ErrorCode.EXAM_HAS_ATTEMPT);
        }
        List<ExamPart> partList = examPartRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());
        ExamPart deletePart = null;
        for (ExamPart part : partList) {
            if (part.getId().equals(partId)) {
                deletePart = part;
            }
        }
        if (Objects.isNull(deletePart)) {
            throw new AppException(ErrorCode.PART_NOT_IN_EXAM);
        }
        if (partList.size() == 1) {
            throw new AppException(ErrorCode.PART_LAST_DELETE);
        }

        List<Long> questionIds = questionRepository.findIdByPartId(partId);
        deleteQuestions(questionIds);
        examPartRepository.deleteById(partId);

        // Đánh lại thứ tự: các phần thi phía sau lùi lên 1
        Integer deleteOrder = deletePart.getOrderIndex();
        List<ExamPart> remainPart = examPartRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());
        if (deleteOrder != null) {
            for (ExamPart part : remainPart) {
                if (part.getOrderIndex() != null && part.getOrderIndex() > deleteOrder) {
                    part.setOrderIndex(part.getOrderIndex() - 1);
                }
            }
        }

        recalculateAfterDelete(publicExamId, remainPart);
        return getExamDetailForAdmin(publicExamId);
    }

    // ADMIN: Xóa 1 câu hỏi đã lưu cùng đáp án, lời giải thích
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('EXAM_DELETE')")
    public AdminExamDetailResponse deleteQuestionForAdmin(UUID publicExamId, Long questionId) {
        Exam exam = existingExam(publicExamId);
        if (examRepository.existsAttemptByExamId(exam.getId())) {
            throw new AppException(ErrorCode.EXAM_HAS_ATTEMPT);
        }
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new AppException(ErrorCode.QUESTION_NOT_IN_EXAM));
        if (!question.getExamPart().getExam().getId().equals(exam.getId())) {
            throw new AppException(ErrorCode.QUESTION_NOT_IN_EXAM);
        }

        List<Long> questionIds = new ArrayList<>();
        questionIds.add(questionId);
        deleteQuestions(questionIds);

        List<ExamPart> partList = examPartRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());
        recalculateAfterDelete(publicExamId, partList);
        return getExamDetailForAdmin(publicExamId);
    }

    // Xóa theo thứ tự khóa ngoại: lời giải thích, đáp án -> câu hỏi
    // Câu hỏi có bình luận hoặc báo cáo -> không xóa (giữ dữ liệu người dùng)
    private void deleteQuestions(List<Long> questionIds) {
        if (questionIds.isEmpty()) {
            return;
        }
        if (questionRepository.existsCommentByQuestionIds(questionIds)
                || questionRepository.existsReportByQuestionIds(questionIds)) {
            throw new AppException(ErrorCode.QUESTION_IN_USE);
        }
        explanationRepository.deleteByQuestionIds(questionIds);
        optionRepository.deleteByQuestionIds(questionIds);
        // clearAutomatically -> entity cũ bị bỏ khỏi persistence context, phải load lại bài thi
        questionRepository.deleteByIds(questionIds);
    }

    // Load lại bài thi sau khi xóa, chia đều trọng số và tính lại maxScore, totalQuestion, duration
    private void recalculateAfterDelete(UUID publicExamId, List<ExamPart> partList) {
        Exam exam = existingExam(publicExamId);
        List<Question> questionList = questionRepository.findAllByExamId(exam.getId());
        recalculateExamSummary(exam, partList, questionList);
        redistributeScoreWeight(exam, questionList);
        examRepository.save(exam);
    }

    // Chia đều maxScore cho các câu còn lại, làm tròn 2 chữ số thập phân
    // (lệch mỗi câu <= 0.005 -> luôn qua validateScoreWeight)
    private void redistributeScoreWeight(Exam exam, List<Question> questionList) {
        if (questionList.isEmpty()) {
            return;
        }
        double weight = BigDecimal.valueOf(exam.getMaxScore())
                .divide(BigDecimal.valueOf(questionList.size()), 2, RoundingMode.HALF_UP)
                .doubleValue();
        for (Question question : questionList) {
            question.setScoreWeight(weight);
        }
    }

    private static final Set<String> JLPT_LEVEL = Set.of("N1", "N2", "N3", "N4", "N5");
    private static final long BJT_MAX_SCORE = 800L;
    private static final long JLPT_MAX_SCORE = 180L;
    // FE làm tròn trọng số 2 chữ số thập phân => mỗi câu lệch tối đa 0.005
    private static final BigDecimal SCORE_WEIGHT_TOLERANCE = new BigDecimal("0.005");

    private void updateOption(Question question, List<UpdateOptionRequest> optionRequest,
                              Map<Long, Option> optionMap, Map<Long, List<Option>> optionByQuestion) {
        if (optionRequest == null || optionRequest.isEmpty()) {
            return;
        }
        for (UpdateOptionRequest request : optionRequest) {
            Option option = optionMap.get(request.getOptionId());
            if (Objects.isNull(option) || !option.getQuestion().getId().equals(question.getId())) {
                throw new AppException(ErrorCode.OPTION_NOT_IN_EXAM);
            }
            examUpdateMapping.toUpdateOption(option, request);
        }
        // Sau khi cập nhật, mỗi câu hỏi phải có đúng 1 đáp án đúng
        int countCorrect = 0;
        for (Option option : optionByQuestion.get(question.getId())) {
            if (Boolean.TRUE.equals(option.getIsCorrect())) {
                countCorrect++;
            }
        }
        if (countCorrect != 1) {
            throw new AppException(ErrorCode.QUESTION_CORRECT_OPTION_INVALID);
        }
    }

    // Tạo câu hỏi mới trong part: ít nhất 2 đáp án, mọi optionId null, đúng 1 đáp án đúng
    // Lời giải thích chỉ tạo khi có nội dung
    private Question createQuestion(ExamPart part, UpdateQuestionRequest request,
                                    List<Option> newOption, List<Explanation> newExplanation) {
        List<UpdateOptionRequest> optionRequest = request.getOptions();
        if (optionRequest == null || optionRequest.size() < 2) {
            throw new AppException(ErrorCode.QUESTION_OPTIONS_INVALID);
        }
        Question question = new Question();
        question.setContent(request.getContent());
        question.setScoreWeight(request.getScoreWeight());
        question.setExamPart(part);

        int countCorrect = 0;
        for (UpdateOptionRequest optRequest : optionRequest) {
            if (optRequest.getOptionId() != null) {
                throw new AppException(ErrorCode.OPTION_NOT_IN_EXAM);
            }
            if (Boolean.TRUE.equals(optRequest.getIsCorrect())) {
                countCorrect++;
            }
            Option option = new Option();
            option.setContent(optRequest.getContent());
            option.setIsCorrect(optRequest.getIsCorrect());
            option.setQuestion(question);
            newOption.add(option);
        }
        if (countCorrect != 1) {
            throw new AppException(ErrorCode.QUESTION_CORRECT_OPTION_INVALID);
        }

        UpdateExplanationRequest explanationRequest = request.getExplanation();
        if (explanationRequest != null) {
            if (explanationRequest.getExplanationId() != null) {
                throw new AppException(ErrorCode.EXPLANATION_NOT_IN_EXAM);
            }
            if (explanationRequest.getExplanation() != null && !explanationRequest.getExplanation().isBlank()) {
                Explanation explanation = new Explanation();
                explanation.setQuestion(question);
                explanation.setExplanation(explanationRequest.getExplanation());
                newExplanation.add(explanation);
            }
        }
        return question;
    }

    // Trả về Explanation mới nếu câu hỏi chưa có lời giải thích
    private Explanation updateExplanation(Question question, UpdateExplanationRequest request,
                                          Map<Long, Explanation> explanationByQuestion) {
        if (request == null) {
            return null;
        }
        Explanation explanation = explanationByQuestion.get(question.getId());
        if (request.getExplanationId() != null
                && (Objects.isNull(explanation) || !explanation.getId().equals(request.getExplanationId()))) {
            throw new AppException(ErrorCode.EXPLANATION_NOT_IN_EXAM);
        }
        if (Objects.isNull(explanation)) {
            // Câu chưa có giải thích mà nội dung rỗng -> không tạo bản ghi rỗng
            if (request.getExplanation() == null || request.getExplanation().isBlank()) {
                return null;
            }
            explanation = new Explanation();
            explanation.setQuestion(question);
            explanation.setExplanation(request.getExplanation());
            return explanation;
        }
        explanation.setExplanation(request.getExplanation());
        return null;
    }

    // maxScore: BJT 800, JLPT 180 | totalQuestion: số câu hỏi | duration: tổng thời gian các phần thi
    private void recalculateExamSummary(Exam exam, List<ExamPart> partList, List<Question> questionList) {
        if (exam.getExamType().equals(ExamType.BJT.name())) {
            exam.setMaxScore(BJT_MAX_SCORE);
        } else {
            exam.setMaxScore(JLPT_MAX_SCORE);
        }
        exam.setTotalQuestion((long) questionList.size());
        int duration = 0;
        for (ExamPart part : partList) {
            if (part.getDuration() != null) {
                duration += part.getDuration();
            }
        }
        exam.setDuration(duration);
    }

    // |Tổng trọng số - maxScore| <= số câu * 0.005 (chấp nhận lệch do FE làm tròn)
    private void validateScoreWeight(Exam exam, List<Question> questionList) {
        if (questionList.isEmpty()) {
            return;
        }
        // Cộng bằng BigDecimal để không sai số dấu phẩy động khi độ lệch chạm đúng ngưỡng
        // (vd JLPT 32 câu: 5.63 x 32 = 180.16, lệch 0.16 = ngưỡng 32 x 0.005)
        // BigDecimal.valueOf(double) lấy đúng chuỗi thập phân ngắn nhất: 5.63 -> "5.63"
        BigDecimal total = BigDecimal.ZERO;
        for (Question question : questionList) {
            if (question.getScoreWeight() != null) {
                total = total.add(BigDecimal.valueOf(question.getScoreWeight()));
            }
        }
        BigDecimal tolerance = SCORE_WEIGHT_TOLERANCE.multiply(BigDecimal.valueOf(questionList.size()));
        BigDecimal deviation = total.subtract(BigDecimal.valueOf(exam.getMaxScore())).abs();
        if (deviation.compareTo(tolerance) > 0) {
            throw new AppException(ErrorCode.SCORE_WEIGHT_INVALID);
        }
    }

    public Exam existingExam(UUID publicExamId) {
        Exam exam = examRepository.findByPublicId(publicExamId)
                .orElseThrow(() -> new AppException(ErrorCode.EXAM_NOT_FOUND));
        return exam;
    }

    public List<Exam> findExamByListPublicId(List<UUID> publicExamId) {
        List<Exam> exam = examRepository.findByListPublicId(publicExamId);
        return exam;
    }
}
