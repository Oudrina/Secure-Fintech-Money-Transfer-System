package com.audrina.security.deposit;

import org.springframework.stereotype.Component;

@Component
public class DepositMapper {
    public  DepositResponse depositResponse(Deposit deposit){

       DepositResponse depositResponse = new DepositResponse();
       depositResponse.setAccountNumber(deposit.getAccount().getAccountNumber());
       depositResponse.setAmount((deposit.getAmount()));
       depositResponse.setCurrency(deposit.getCurrency());
       depositResponse.setReference(deposit.getReference());
       depositResponse.setStatus(deposit.getStatus());
       depositResponse.setCreatedDate(deposit.getCreatedAt());
       return depositResponse;
    }

}
