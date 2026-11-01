package com.example.exam_system.features.exam.service;

import com.example.exam_system.common.enums.ExamType;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.dto.response.*;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.mapper.ExamDetailMapping;
import com.example.exam_system.features.exam.mapper.ExamMapping;
import com.example.exam_system.features.exam.repository.*;
import com.example.exam_system.features.exam.repository.projection.ExamDetailProjection;
import com.example.exam_system.features.exam.repository.projection.ExamProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.data.domain.PageRequest.of;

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
    private final ExamMapping examMapping;
    private final ExamDetailMapping examDetailMapping;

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
            User user = userService.findByUserName(authentication.getName());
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
        User user = userService.findByUserName(authentication.getName());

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
