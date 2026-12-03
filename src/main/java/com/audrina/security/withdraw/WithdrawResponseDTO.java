package com.audrina.security.withdraw;

import com.audrina.security.transfer.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawResponseDTO {
    private String accountNumber;
    private BigDecimal amount;
    private TransactionStatus status;
    private LocalDateTime createdAt;
}
