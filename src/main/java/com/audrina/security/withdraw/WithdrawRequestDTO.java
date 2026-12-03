package com.audrina.security.withdraw;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawRequestDTO {
    @NotBlank(message = "AccountNumber cannot be blank")
    private String accountNumber;
    @NotNull(
            message = "Amount required"
    )
    @DecimalMin(value = "0.01",
            message = "Amount amount must be greater than zero")
    private BigDecimal amount;
    @NotBlank(message = "Description required")

    private String description;
}
