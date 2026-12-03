package com.audrina.security.unitTest;

import com.audrina.security.account.*;
import com.audrina.security.customer.Customer;
import com.audrina.security.customer.CustomerRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private AccountNumberGenerator accountNumberGenerator;
    @Mock
    private AccountPersistenceService persistenceService;
    @Mock
    private AccountMapper mapper;
    @InjectMocks
    private AccountService accountService;

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();

    }

    @Test
    void createAccountShouldRetryWhenAccountNumberCollides() {
        Customer customer = new Customer();
        customer.setEmail("email@example.com");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "email@example.com",
                        null
                )

        );

        when(customerRepository.findByEmail("email@example.com"))
                .thenReturn(Optional.of(customer));

        AccountRequest request = new AccountRequest();
        Account firstAccount = new Account();
        Account secondAccount = new Account();

        when(mapper.toEntity(request))
                .thenReturn(firstAccount, secondAccount);
        when(accountNumberGenerator.generateAccountNumber())
                .thenReturn("1804792320", "7293846150");

        ConstraintViolationException constraintViolationException =
                mock(ConstraintViolationException.class);

        when(constraintViolationException.getConstraintName())
                .thenReturn("uk_accounts_account_number");

        DataIntegrityViolationException collission = new DataIntegrityViolationException(
                "Duplicate Number exist",
                constraintViolationException
        );

        when(persistenceService.accountPersistence(firstAccount))
                .thenThrow(collission);

        when(persistenceService.accountPersistence(secondAccount))
                .thenReturn(secondAccount);

        Account result = accountService.createAccount(request);

        assertNotNull(result);

        verify(accountNumberGenerator, times(2))
                .generateAccountNumber();
        verify(persistenceService, times(2))
                .accountPersistence(any(Account.class));

    }

    @Test
    void createAccountShouldFailAfterFiveAttempts(){
//        Arrange
        Customer customer = new Customer();
        customer.setEmail("email@example.com");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "email@example.com",
                        null
                )

        );

        when(customerRepository.findByEmail("email@example.com"))
                .thenReturn(Optional.of(customer));

        AccountRequest request = new AccountRequest();

        ConstraintViolationException constraintViolationException =
                mock(ConstraintViolationException.class);

        when(constraintViolationException.getConstraintName())
                .thenReturn("uk_accounts_account_number");

        DataIntegrityViolationException collission = new DataIntegrityViolationException(
                "Duplicate Number exist",
                constraintViolationException
        );

        when(accountNumberGenerator.generateAccountNumber()).thenReturn(
                "1804792320",
                "1804792321",
                "1804792322",
                "1804792323",
                "1804792324"
        );
        
        when(mapper.toEntity(request))
                .thenAnswer(invocationOnMock -> new
                Account());

        when(persistenceService.accountPersistence(any(Account.class)))
                .thenThrow(collission);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> accountService.createAccount(request)
        );

        assertEquals(
                "Account creation failed. Max attempts reached",
                exception.getMessage()
        );



//        Act and assert
        verify(accountNumberGenerator, times(5))
                .generateAccountNumber();
        verify(persistenceService, times(5))
                .accountPersistence(any(Account.class));


    }

}
