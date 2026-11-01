package com.example.exam_system.features.flashcard.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "card_item")
@Getter
@Setter
public class CardItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID publicId;

    private String word;

    @Column(name = "sino_vietnamese")
    private String sinoVietnamese; // âm hán việt

    private String meaning; // nghĩa tiếng việt

    private String type; // danh, động, tính từ

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_set_id")
    private CardSet cardSet;

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
    }
}
