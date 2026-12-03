package com.audrina.security.withdraw;

import org.springframework.stereotype.Service;

@Service
public class WithdrawMapper {

    public WithdrawResponseDTO toWithdrawResponseDTO(Withdraw withdraw) {
        WithdrawResponseDTO response = new WithdrawResponseDTO();
        response.setAccountNumber(withdraw.getAccount().getAccountNumber());
        response.setAmount(withdraw.getAmount());
        response.setStatus(withdraw.getStatus());
        response.setCreatedAt(withdraw.getCreatedAt());
        return response;
    }

}
