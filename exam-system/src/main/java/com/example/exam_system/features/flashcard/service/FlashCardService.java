package com.example.exam_system.features.flashcard.service;

import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FlashCardService {
    private static final int MAX_CARD_SET_PAGE_SIZE = 15;

    private final CardSetRepository cardSetRepository;
    private final CardItemRepository cardItemRepository;
    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final CardSetMapping cardSetMapping;
    private final CardItemMapping cardItemMapping;

    @Transactional(rollbackFor = Exception.class)
    public void createCard(CreateCardSetRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        User user = userService.findByUserName(authentication.getName());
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
    public CardItemDetailResponse createCardItem(UUID publicCardSetId, CreateCardItemRequest request) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedCardSet(user, publicCardSetId);
        CardItem item = cardItemMapping.toCardItem(request);
        item.setCardSet(cardSet);
        cardItemRepository.save(item);
        return toCardItemDetail(item);
    }


    // Cập nhật 1 CardItem theo cardItemPublicId, chỉ chủ bộ thẻ mới được sửa
    @Transactional(rollbackFor = Exception.class)
    public CardItemDetailResponse updateCardItem(CardItemRequest request) {
        User user = getCurrentUser();
        CardItem item = getOwnedCardItem(user, request.getCardItemPublicId());
        cardItemMapping.updateCardItem(item, request);
        cardItemRepository.save(item);
        return toCardItemDetail(item);
    }


    // Xóa 1 CardItem theo cardItemPublicId, chỉ chủ bộ thẻ mới được xóa
    @Transactional(rollbackFor = Exception.class)
    public void deleteCardItem(UUID cardItemPublicId) {
        User user = getCurrentUser();
        CardItem item = getOwnedCardItem(user, cardItemPublicId);
        cardItemRepository.delete(item);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCardSet(UUID publicCardSetId) {
        User user = getCurrentUser();
        CardSet cardSet = getOwnedCardSet(user, publicCardSetId);
        // Xóa các thẻ trước để không vướng khóa ngoại card_set_id
        cardItemRepository.deleteByCardSetId(cardSet.getId());
        cardSetRepository.delete(cardSet);
    }


    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return userService.findByUserName(authentication.getName());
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
