package com.audrina.security.withdraw;

import com.audrina.security.account.Account;
import com.audrina.security.account.AccountRepository;
import com.audrina.security.account.AccountStatus;
import com.audrina.security.customer.Customer;
import com.audrina.security.customer.CustomerRepository;
import com.audrina.security.exception.AccountNotActiveException;
import com.audrina.security.exception.AccountNotFoundException;
import com.audrina.security.exception.InsufficientFundsExceptions;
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
public class WithdrawService {
    private final WithdrawRepository withdrawRepository;
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final WithdrawMapper mapper;

    private Customer getAuthenticatedCustomer() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return customerRepository.findByEmail(email).orElseThrow(
                () -> new UserNameNotFoundException("Username not found")
        );

    }

    private Account getAuthenticatedAccount(Long customerId, String accountNumber) {
        return accountRepository.findCustomerAccountForUpdate(customerId, accountNumber).orElseThrow(
                () -> new AccountNotFoundException("Account not found with" + customerId + "and" + accountNumber)
        );


    }

    private void validateAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException("Account not active");
        }

    }

    private void validateWithdrawalAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private void validateSufficientFunds(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) <= 0) {
            throw new InsufficientFundsExceptions("Insufficient funds");
        }
    }

    private void deductWithdrawalAmount(Account account, BigDecimal amount) {
        account.setBalance(account.getBalance().subtract(amount));
    }

    private Withdraw createWithdraw(Account account,
                                    BigDecimal amount,
                                    String description) {
        Withdraw withdraw = new Withdraw();
        withdraw.setAccount(account);
        withdraw.setAmount(amount);
        withdraw.setReference(UUID.randomUUID().toString());
        withdraw.setDescription(description);
        withdraw.setStatus(TransactionStatus.SUCCESSFUL);
        return withdrawRepository.save(withdraw);
    }

    @Transactional
    public WithdrawResponseDTO withdrawal(WithdrawRequestDTO request) {

        Long customerId = getAuthenticatedCustomer().getId();

        Account account = getAuthenticatedAccount(customerId, request.getAccountNumber());

        validateAccount(account);
        validateWithdrawalAmount(request.getAmount());
        validateSufficientFunds(account, request.getAmount());
        deductWithdrawalAmount(account, request.getAmount());
        Withdraw savedWithdrawal = createWithdraw(account,
                request.getAmount(),
                request.getDescription());


        return mapper.toWithdrawResponseDTO(savedWithdrawal);

    }
}
