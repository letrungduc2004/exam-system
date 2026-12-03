package com.example.exam_system.features.flashcard.entity;

import com.example.exam_system.features.exam.entity.Question;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

// Thẻ câu hỏi: 1 câu hỏi bài thi được lưu vào bộ thẻ (CardSet kind = QUESTION) để làm lại
@Entity
@Table(name = "card_question",
        uniqueConstraints = @UniqueConstraint(columnNames = {"card_set_id", "question_id"}))
@Getter
@Setter
public class CardQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID publicId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_set_id", nullable = false)
    private CardSet cardSet;

    // Trỏ thẳng tới câu hỏi gốc: admin sửa câu hỏi thì thẻ cập nhật theo.
    // Câu hỏi của bài thi đã có lượt làm thì không xóa được, nên khóa ngoại này an toàn.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Lượt thi gốc và đáp án đã chọn lúc đó, lưu giá trị thường (không khóa ngoại)
    // để xóa lượt thi / sửa đáp án không ảnh hưởng tới thẻ
    @Column(name = "source_attempt_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID sourceAttemptId;

    @Column(name = "wrong_option_id")
    private Long wrongOptionId;

    // Thống kê ôn tập (dùng ở giai đoạn làm lại câu hỏi)
    @Column(name = "correct_count", nullable = false)
    private Integer correctCount = 0;

    @Column(name = "wrong_count", nullable = false)
    private Integer wrongCount = 0;

    @Column(name = "last_result")
    private Boolean lastResult;

    @Column(name = "mastered", nullable = false)
    private Boolean mastered = false;

    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
