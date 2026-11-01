package com.example.exam_system.features.flashcard.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.flashcard.dto.request.CreateCardTestRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardItemRequest;
import com.example.exam_system.features.flashcard.dto.request.CreateCardSetRequest;
import com.example.exam_system.features.flashcard.dto.response.CardItemResponse;
import com.example.exam_system.features.flashcard.dto.response.CardSetResponse;
import com.example.exam_system.features.flashcard.entity.CardItem;
import com.example.exam_system.features.flashcard.entity.CardSet;
import com.example.exam_system.features.flashcard.entity.CardTest;
import com.example.exam_system.features.flashcard.mapper.CardItemMapping;
import com.example.exam_system.features.flashcard.mapper.CardSetMapping;
import com.example.exam_system.features.flashcard.mapper.CardTestMapping;
import com.example.exam_system.features.flashcard.repository.CardSetRepository;
import com.example.exam_system.features.flashcard.repository.CardItemRepository;
import com.example.exam_system.features.flashcard.repository.CardTestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashCardService {
    private final CardSetRepository cardSetRepository;
    private final CardItemRepository cardItemRepository;
    private final CardTestRepository cardTestRepository;
    private final UserService userService;
    private final CardSetMapping cardSetMapping;
    private final CardItemMapping cardItemMapping;
    private final CardTestMapping cardTestMapping;

    @Transactional(rollbackFor = Exception.class)
    public void createCard(CreateCardSetRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        String userName = authentication.getName();
        User user = userService.findByUserName(userName);
        CardSet cardSet = cardSetMapping.toCardSet(request);
        cardSet.setUser(user);
        if (userName != null && userName.equals("admin")) {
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
            String userName = authentication.getName();
            User user = userService.findByUserName(userName);
            cardSet = cardSetRepository.getCardSet(user.getId(), type);
        }
        return cardSet;
    }


    // Lấy danh sách CardItem, hiển thị theo publicCardSetId
    // Chỉ khi đăng nhập mới được làm
    public List<CardItemResponse> getCardItem(UUID publicCardSetId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByUserName(authentication.getName());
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


    // Lưu card trong quá trình làm
//    @Transactional(rollbackFor = Exception.class)
//    public void learningCard(List<CreateCardTestRequest> request) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null
//                || authentication instanceof AnonymousAuthenticationToken) {
//            throw new AppException(ErrorCode.UNAUTHORIZED);
//        }
//        String userName = authentication.getName();
//        User user = userService.findByUserName(userName);
//
//
//        List<Long> cardItemId = request.stream().map(x -> x.getCardItemId())
//                .collect(Collectors.toList());
//        List<CardItem> item = cardItemRepository.findAllById(cardItemId);
//        Map<Long, CardItem> mapping = item.stream().collect(Collectors.toMap(
//                x -> x.getId(),
//                x -> x
//        ));
//
//        List<CardTest> test = new ArrayList<>();
//        for (CreateCardTestRequest testRequest : request) {
//            Long id = testRequest.getCardItemId();
//            CardTest c = CardTest.builder()
//                    .cardItem(mapping.get(id))
//                    .isRemember(testRequest.getIsRemember())
//                    .user(user)
//                    .build();
//            test.add(c);
//        }
//        cardTestRepository.saveAll(test);
//    }
}
