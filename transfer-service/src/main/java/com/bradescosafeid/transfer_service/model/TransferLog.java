package com.bradescosafeid.transfer_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class TransferLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(name = "recipient_key")
    private String recipientKey;

    @Column(name = "user_max_value")
    private BigDecimal userMaxValue;

    @Column(name = "transfer_amount")
    private BigDecimal transferAmount;

    private String status;

    private LocalDateTime timestamp;
}