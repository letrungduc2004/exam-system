package com.example.exam_system.features.news.entity;
import com.example.exam_system.features.account.entity.Instructor;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Table(name = "news")
@Entity
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class News {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    UUID publicId;
    // thong-bao, du-hoc-viec-lam, meo-thi
    String category;
    String title;
    @Column(length = 1000)
    String subTitle;

    @Temporal(TemporalType.DATE)
    Date date;

    String readTime; // Thời gian đọc: 5 phút
    String image;
    Long views; //  "6.9k"
    Boolean isHero;
    Boolean isTrending;
    Boolean isPopular;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id")
    Instructor instructor;

    @OneToMany(mappedBy = "news",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE, CascadeType.PERSIST}, orphanRemoval = true)
    List<NewsDetail> detail = new ArrayList<>();

    public void addNewsAndNewsDetail(NewsDetail d) {
        this.detail.add(d);
        d.setNews(this);
    }

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
    }
}
