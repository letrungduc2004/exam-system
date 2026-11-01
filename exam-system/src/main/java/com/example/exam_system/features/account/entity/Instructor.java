package com.example.exam_system.features.account.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Table(name = "instructors")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    UUID publicId;

    @Column(name = "full_name", nullable = false)
    String fullName;

    @Column(name = "avatar_url", nullable = false)
    String avatar;

    @Column(nullable = false)
    String subtitle;

    @Column(columnDefinition = "TEXT")
    String bio;

    @Column(nullable = false)
    String skill;

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
    }
}
