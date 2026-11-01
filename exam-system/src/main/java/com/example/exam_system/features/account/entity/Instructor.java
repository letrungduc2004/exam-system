package com.example.exam_system.features.account.entity;

import jakarta.persistence.*;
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
}
