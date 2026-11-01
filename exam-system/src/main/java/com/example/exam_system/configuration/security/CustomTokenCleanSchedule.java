package com.example.exam_system.configuration.security;

import com.example.exam_system.features.account.entity.InvalidateToken;
import com.example.exam_system.features.account.repository.InvalidateTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CustomTokenCleanSchedule {
    private final InvalidateTokenRepository invalidateTokenRepository;

    @Scheduled(cron = "0 0 0,12 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void cleanInvalidateToken() {
        invalidateTokenRepository.cleanUpToken();
    }
}
