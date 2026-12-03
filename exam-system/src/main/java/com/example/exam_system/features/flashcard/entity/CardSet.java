package com.example.exam_system.features.flashcard.entity;

import com.example.exam_system.features.account.entity.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "card_set")
@Getter
@Setter
public class CardSet {
    public static final String KIND_VOCAB = "VOCAB";
    public static final String KIND_QUESTION = "QUESTION";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID publicId;

    private String name;

    private String level; // N5, N4, N3

    @Column(name = "type")
    private String type; // hệ thống, student

    private String description;

    // Loại thẻ trong bộ: VOCAB (thẻ từ vựng để lật) | QUESTION (câu hỏi bài thi để làm lại)
    // Dữ liệu cũ chưa có giá trị -> coi là VOCAB
    @Column(name = "kind", length = 20)
    private String kind;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public boolean isQuestionKind() {
        return KIND_QUESTION.equals(this.kind);
    }

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
        if (this.kind == null) {
            this.kind = KIND_VOCAB;
        }
    }
}
