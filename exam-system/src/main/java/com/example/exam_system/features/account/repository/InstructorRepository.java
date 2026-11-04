package com.example.exam_system.features.account.repository;

import com.example.exam_system.features.account.dto.response.InstructorSummaryResponse;
import com.example.exam_system.features.account.entity.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    Optional<Instructor> findByPublicId(UUID publicId);

    @Query("select new com.example.exam_system.features.account.dto.response.InstructorSummaryResponse(" +
            "i.publicId, i.fullName, i.avatar) " +
            "from Instructor i " +
            "order by i.fullName asc")
    List<InstructorSummaryResponse> getInstructors();
}
