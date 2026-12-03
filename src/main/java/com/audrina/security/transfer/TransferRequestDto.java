package com.audrina.security.transfer;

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
public class TransferRequestDto {
    @NotBlank(message = "Source Account number cannot be blank")
    private String sourceAccountNumber;
    @NotBlank(message = "Destination  Account number cannot be blank")
    private String destinationAccountNumber;
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01",
            message = "Deposit amount must be greater than zero")
    private BigDecimal amount;
    @NotBlank(message = "Description required")
    private String description;


}
