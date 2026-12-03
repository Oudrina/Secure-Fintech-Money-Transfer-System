package com.audrina.security.account;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


//handles each database save transaction.
@Service
@RequiredArgsConstructor
public class AccountPersistenceService {
    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;

    @Transactional
    public Account accountPersistence(Account account) {
        return accountRepository.saveAndFlush(account);
    }
}
