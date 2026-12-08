package com.example.exam_system.features.exam_attempt.repository;

import com.example.exam_system.features.exam_attempt.dto.request.AnswerRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Vì sao không dùng studentAnswerRepository.saveAll():
 * - Entity StudentAnswer dùng GenerationType.IDENTITY nên Hibernate phải chạy INSERT ngay
 *   để lấy ID -> tự tắt JDBC batch cho INSERT, mỗi dòng là một round trip.
 * - Ở đây đi thẳng JDBC, không tạo entity, không cần lấy ID về -> MySQL tự sinh ID cho cả lô.
 */
@Repository
@RequiredArgsConstructor
public class StudentAnswerBatchRepository {

    // Số dòng tối đa mỗi lô gửi xuống DB, đủ số này thì executeBatch một lần
    private static final int BATCH_SIZE = 500;

    private static final String UPSERT_SQL =
            "INSERT INTO student_responses (attempt_id, question_id, selected_option_id, updated_at) " +
            "VALUES (?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "selected_option_id = VALUES(selected_option_id), " +
            "updated_at = VALUES(updated_at)";

    private final DataSource dataSource;

    public void batchUpsert(Long attemptId, List<AnswerRequest> answers) {
        if (Objects.isNull(answers) || answers.isEmpty()) {
            return;
        }
        Connection connection = DataSourceUtils.getConnection(dataSource);
        try (PreparedStatement ps = connection.prepareStatement(UPSERT_SQL)) {
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            int count = 0;
            for (AnswerRequest answer : answers) {
                ps.setLong(1, attemptId);
                ps.setLong(2, answer.getQuestionId());
                ps.setObject(3, answer.getOptionId(), Types.BIGINT);
                ps.setTimestamp(4, now);
                ps.addBatch();
                count++;
                if (count % BATCH_SIZE == 0) {
                    ps.executeBatch();
                }
            }
            if (count % BATCH_SIZE != 0) {
                ps.executeBatch();
            }
        } catch (SQLException e) {
            throw new DataAccessResourceFailureException("Lỗi batch upsert bảng student_responses", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }
}
