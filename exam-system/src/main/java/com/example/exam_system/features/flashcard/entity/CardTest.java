package com.example.exam_system.features.flashcard.entity;

import com.example.exam_system.features.account.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "card_test")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_remember")
    private Boolean isRemember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_card_id")
    private CardItem cardItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
