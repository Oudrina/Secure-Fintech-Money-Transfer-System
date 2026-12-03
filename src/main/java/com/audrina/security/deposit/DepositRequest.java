package com.audrina.security.deposit;

import com.audrina.security.account.Account;
import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepositRequest {
    @NotBlank(message = "Account number is required")
    private String  accountNumber;
    @NotNull(message = "Amount must be greater than 0")
    @DecimalMin(value = "0.01",
            message = "Deposit amount must be greater than zero")
    private BigDecimal amount;

}
