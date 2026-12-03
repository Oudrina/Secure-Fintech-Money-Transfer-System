package com.audrina.security.account;

import com.audrina.security.customer.Customer;
import com.audrina.security.customer.CustomerRepository;
import com.audrina.security.exception.AccountNotFoundException;
import com.audrina.security.exception.UserNameNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

//coordinates account creation and retries.

@Service
@RequiredArgsConstructor
public class AccountService {
    private final CustomerRepository customerRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final AccountPersistenceService persistenceService;
    private final AccountRepository accountRepository;
    private final AccountMapper mapper;

    private static final int MAX_ATTEMPTS = 5;


    public Customer getAuthenticatedCustomer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return customerRepository.findByEmail(email).orElseThrow(
                () -> new UserNameNotFoundException("Customer with email " + email + " not found")
        );
    }

    private Account buildAccount(Customer customer, String accountNumber, AccountRequest request) {

        Account account = mapper.toEntity(request);
        account.setAccountNumber(accountNumber);
        account.setCustomer(customer);
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(BigDecimal.ZERO);
        return account;


    }

    private boolean isAccountNumberCollision(DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation) {
                return "uk_accounts_account_number"
                        .equalsIgnoreCase(violation.getConstraintName());

            }
            cause = cause.getCause();
        }
        return false;
    }

    public Account createAccount(AccountRequest request) {

        Customer customer = getAuthenticatedCustomer();


        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            String accountNumber = accountNumberGenerator.generateAccountNumber();
            Account account = buildAccount(customer,
                    accountNumber,
                    request);

            try {
                return persistenceService.accountPersistence(account);

            } catch (DataIntegrityViolationException e) {
                if (!isAccountNumberCollision(e)) {
                    throw e;
                }
                if (attempt == MAX_ATTEMPTS) {
                    throw new IllegalStateException("Account creation failed. Max attempts reached", e);
                }
            }

        }

        throw new IllegalStateException("Account creation failed");
    }

    public List<AccountResponse> getCustomerAccounts() {
        Customer customer = getAuthenticatedCustomer();

        List<Account> account = accountRepository.findByCustomerId(customer.getId());

        return account.stream().map(
                mapper::toResponse
        ).toList();


    }

    public AccountResponse getCustomerAccountByAccountNumber(String accountNumber) {
        Customer customer = getAuthenticatedCustomer();

        Account account = accountRepository
                .findByCustomerIdAndAccountNumber(customer.getId(), accountNumber).orElseThrow(
                        () -> new AccountNotFoundException("Account not Found")
                );


        return mapper.toResponse(account);
    }


}
