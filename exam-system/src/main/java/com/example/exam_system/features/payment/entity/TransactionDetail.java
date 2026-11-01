package com.example.exam_system.features.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransactionDetail {

    @Id
    // Id webHook gửi về
    // (ID giao dịch trên SePay. Giá trị này không đổi qua mọi lần retry và replay, dùng làm khóa chống trùng.)
    private Long id;

    // Tên ngân hàng
    private String gateway;

    // Ngày chuyển
    private LocalDateTime transactionDate;

    // Mã tham chiếu từ ngân hàng
    @Column(unique = true)
    private String referenceCode;

    // Nội dung chuyển khoản
    private String content;

    // Số tiền giao dịch
    private Long transferAmount;

    // in (tiền vào) hoặc out (tiền ra)
    private String transferType;

    @ManyToOne
    @JoinColumn(name = "order_id")
    Order order;
}
