package com.example.exam_system.configuration.security;

import com.example.exam_system.common.enums.Role;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.repository.RoleRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ApplicationInitConfig implements ApplicationRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!userRepository.existsByUserName("admin")) {
            List<com.example.exam_system.features.account.entity.Role> role = roleRepository.findAllById(List.of(Role.ADMIN.name()));
            User user = User.builder()
                    .userName("admin")
                    .createdAt(new Date())
                    .email("admin@gmail.com")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(new HashSet<>(role))
                    .status(true)
                    .build();
            userRepository.save(user);
        }
    }
}
