package com.audrina.security.deposit;

import com.audrina.security.transfer.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepositResponse {
    private  String accountNumber;
    private  String reference;
    private BigDecimal amount;
    private String currency;
    private TransactionStatus status;
    private LocalDateTime createdDate;
}
