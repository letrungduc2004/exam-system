package com.example.exam_system.config.app_init;

import com.example.exam_system.common.enums.Role;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.repository.RoleRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ApplicationInitConfig implements ApplicationRunner {
    // Email tài khoản admin mặc định, dùng chung cho các query loại admin khỏi thống kê
    public static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String SCRIPT_PATH = "db/insert_data_init.sql";
    private final DataSource dataSource;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userRepository.count() == 0) {
            runDataScript();
        }

//        if (!userRepository.existsByEmail(ADMIN_EMAIL)) {
//            List<com.example.exam_system.features.account.entity.Role> role = roleRepository.findAllById(List.of(Role.ADMIN.name()));
//            User user = User.builder()
//                    .createdAt(new Date())
//                    .email(ADMIN_EMAIL)
//                    .password(passwordEncoder.encode("admin123"))
//                    .roles(new HashSet<>(role))
//                    .status(true)
//                    .build();
//            userRepository.save(user);
//        }
    }

    private void runDataScript() throws SQLException {
        EncodedResource script = new EncodedResource(new ClassPathResource(SCRIPT_PATH), StandardCharsets.UTF_8);
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            try {
                ScriptUtils.executeSqlScript(connection, script);
            } finally {
                statement.execute("UNLOCK TABLES");
                statement.execute("SET FOREIGN_KEY_CHECKS = 1");
            }
        }
    }
}
