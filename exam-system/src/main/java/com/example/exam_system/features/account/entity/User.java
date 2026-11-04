package com.example.exam_system.features.account.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.*;

@Table(name = "users")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.UUID)
    UUID id;

    @Column(name = "username", unique = true, nullable = false)
    String userName;

    @Column(name = "full_name")
    String fullName;

    @Column(nullable = false, unique = true)
    String email;

    @Column(nullable = false)
    String password;

    @Temporal(TemporalType.DATE)
    @Column(name = "created_at")
    Date createdAt ;

    // true: được phép đăng nhập, false: tài khoản bị khóa
    // DEFAULT 1 để khi thêm cột vào bảng đã có dữ liệu, các tài khoản cũ không bị khóa
    @Builder.Default
    @Column(name = "status", nullable = false, columnDefinition = "BIT(1) DEFAULT 1")
    boolean status = true;

    @ManyToMany
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_name"))
    Set<Role> roles = new HashSet<>();
}
