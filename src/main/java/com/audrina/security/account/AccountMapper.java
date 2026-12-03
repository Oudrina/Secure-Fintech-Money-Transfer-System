package com.audrina.security.account;

import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public Account toEntity(AccountRequest request) {
        Account newAccount = new Account();
        newAccount.setAccountType(request.getAccountType());
        newAccount.setCurrency(request.getCurrency());
        return newAccount;

    }

    public AccountResponse toResponse(Account account) {
        AccountResponse newAccount = new AccountResponse();
        newAccount.setAccountNumber(account.getAccountNumber());
        newAccount.setAccountType(account.getAccountType());
        newAccount.setCurrency(account.getCurrency());
        newAccount.setBalance(account.getBalance());
        newAccount.setStatus(account.getStatus());
        return newAccount;

    }
}
