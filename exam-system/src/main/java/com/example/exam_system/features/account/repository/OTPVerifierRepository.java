package com.example.exam_system.features.account.repository;

import com.example.exam_system.features.account.entity.OTPVerifier;
import com.example.exam_system.features.account.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OTPVerifierRepository extends JpaRepository<OTPVerifier, Long> {

    @Query("select o from OTPVerifier o " +
            "join o.user u " +
            "where u.email =:mail and o.otp =:otpVerified")
    Optional<OTPVerifier> findByMailAndOtp(String mail, String otpVerified);
}
