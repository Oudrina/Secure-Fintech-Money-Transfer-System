package com.audrina.security.transfer;

import com.audrina.security.account.Account;
import com.audrina.security.account.AccountRepository;
import com.audrina.security.account.AccountStatus;
import com.audrina.security.customer.Customer;
import com.audrina.security.customer.CustomerRepository;
import com.audrina.security.exception.AccountNotFoundException;
import com.audrina.security.exception.InsufficientFundsExceptions;
import com.audrina.security.exception.UserNameNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final CustomerRepository customerRepository;
    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final TransferMapper transferMapper;

    private Customer getAuthenticatedCustomer() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return customerRepository.findByEmail(email).orElseThrow(
                () -> new UserNameNotFoundException("Username not found")
        );
    }

    public List<Account> getAccountsForTransfer(Customer customer,
                                                String sourceAccountNumber,
                                                String destinationAccountNumber) {
        List<Long> accountIds = accountRepository.findAccountIdsForTransfer(
                List.of(sourceAccountNumber, destinationAccountNumber)

        );
        if (accountIds.size() != 2) {
            throw new AccountNotFoundException("Account not found");
        }

        List<Account> accounts = new ArrayList<>();
        for (Long id : accountIds) {
            Account account = accountRepository.findAccountByIdForUpdate(id)
                    .orElseThrow(() -> new AccountNotFoundException("Account  number not found")
                    );

            accounts.add(account);
        }

        Account sourceAccount = accounts.stream().filter(account -> account.getAccountNumber()
                        .equals(sourceAccountNumber))
                .findFirst().orElseThrow(
                        () -> new AccountNotFoundException("Source account not found")
                );
        if (!sourceAccount.getCustomer().getId().equals(customer.getId())) {
            throw new AccountNotFoundException("Source account not found");
        }

        return accounts;
    }


    private void validateAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account status is not ACTIVE");
        }
    }

    private void validateCurrency(Account sourceAccount, Account destinationAccount) {

        if (!sourceAccount.getCurrency().equals(destinationAccount.getCurrency())) {
            throw new IllegalArgumentException("Currencies do not match");
        }
    }

    private void validateTransferAmount(Account sourceAccount, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }

        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsExceptions("Insufficient funds");
        }
    }

    private void updateBalance(Account sourceAccount, Account destinationAccount,
                               BigDecimal amount) {

        sourceAccount.setBalance(
                sourceAccount.getBalance().subtract(amount)
        );

        destinationAccount.setBalance(
                destinationAccount.getBalance().add(amount)
        );
    }

    private Transfer saveTransfer(Account sourceAccount,
                                  Account destinationAccount,
                                  BigDecimal amount,
                                  String description) {

        Transfer transfer = new Transfer();
        transfer.setReference(UUID.randomUUID().toString());
        transfer.setDescription(description);
        transfer.setAmount(amount);
        transfer.setSourceAccount(sourceAccount);
        transfer.setDestinationAccount(destinationAccount);
        transfer.setCurrency(sourceAccount.getCurrency());
        transfer.setStatus(TransactionStatus.SUCCESSFUL);

        return transferRepository.save(transfer);

    }

    @Transactional
    public TransferResponse createTransfer(TransferRequestDto request) {
        // 1. Identify authenticated customer
        Customer customer = getAuthenticatedCustomer();

//        2. retrive boith locked accounts

        List<Account> accounts = getAccountsForTransfer(
                customer,
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber()
        );
        // 3. Identify source and destination
        Account sourceAccount = accounts.stream().filter(
                        account -> account.getAccountNumber()
                                .equals(request.getSourceAccountNumber()))
                .findFirst().orElseThrow(
                        () -> new AccountNotFoundException("Source account not found")
                );
        Account destinationAccount = accounts.stream().filter(
                account -> account.getAccountNumber()
                        .equals(request.getDestinationAccountNumber())).findFirst().orElseThrow(
                () -> new AccountNotFoundException("Destination account not found")
        );
//            // 4. Prevent transferring to the same account

        if (sourceAccount.getId().equals(destinationAccount.getId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

//        5 Validate both account
        validateAccount(sourceAccount);
        validateAccount(destinationAccount);

//        Validate Currency

        validateCurrency(sourceAccount,
                destinationAccount);
//        Validate amount
        validateTransferAmount(sourceAccount,
                request.getAmount());
//        Update Balance
        updateBalance(sourceAccount,
                destinationAccount,
                request.getAmount());

//        save record

        Transfer savedTransfer = saveTransfer(sourceAccount,
                destinationAccount,
                request.getAmount(),
                request.getDescription());

        return transferMapper.toResponse(savedTransfer);
    }


}
