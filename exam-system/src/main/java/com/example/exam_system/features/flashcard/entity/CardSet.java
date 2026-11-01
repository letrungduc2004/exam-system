package com.example.exam_system.features.flashcard.entity;

import com.example.exam_system.features.account.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "card_set")
@Getter
@Setter
public class CardSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String level; // N5, N4, N3

    @Column(name = "type")
    private String type; // hệ thống, student

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
