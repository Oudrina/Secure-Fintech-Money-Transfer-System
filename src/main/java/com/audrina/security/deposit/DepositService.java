package com.audrina.security.deposit;

import com.audrina.security.account.Account;
import com.audrina.security.account.AccountRepository;
import com.audrina.security.account.AccountStatus;
import com.audrina.security.customer.Customer;
import com.audrina.security.customer.CustomerRepository;
import com.audrina.security.exception.AccountNotFoundException;
import com.audrina.security.exception.UserNameNotFoundException;
import com.audrina.security.transfer.TransactionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepositService {
    private final DepositRepository depositRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final DepositMapper mapper;


    private Customer getAuthenticatedCustomer() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return customerRepository.findByEmail(email).orElseThrow(
                () -> new UserNameNotFoundException("Username not found")
        );
    }

    private Account getACustomerAccount(Customer customer, String accountNumber) {

        return accountRepository.
                findByCustomerIdAndAccountNumber(customer.getId(), accountNumber).orElseThrow(
                        () -> new AccountNotFoundException("Account number not found")
                );

    }

    private void validateAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not  ACTIVE");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(" Deposit amount must be greater than zero");
        }

    }


    private void updateBalance(Account account, BigDecimal amount) {

        account.setBalance(account.getBalance()
                .add(amount));
    }

    private Deposit saveDeposit(Account account, BigDecimal amount) {
        // Create a new Deposit
        Deposit newDeposit = new Deposit();
        newDeposit.setAccount(account);
        newDeposit.setAmount(amount);
        newDeposit.setCurrency(account.getCurrency());
        newDeposit.setReference(UUID.randomUUID().toString());
        newDeposit.setStatus(TransactionStatus.SUCCESSFUL);
        return depositRepository.save(newDeposit);


    }

    @Transactional
    public DepositResponse createDeposit(DepositRequest request) {

        Customer customer = getAuthenticatedCustomer();

        Account account = getACustomerAccount(customer, request.getAccountNumber());
        validateAccount(account);

        validateAmount(request.getAmount());

        updateBalance(account, request.getAmount());

        Deposit savedDeposit = saveDeposit(account, request.getAmount());

        return mapper.depositResponse(savedDeposit);
    }


}
