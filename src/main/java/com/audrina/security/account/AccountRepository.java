package com.audrina.security.account;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByCustomerId(Long id);

    Optional<Account> findByCustomerIdAndAccountNumber(Long id, String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Account a
            WHERE a.customer.id = :customerId
            AND a.accountNumber = :accountNumber
            """)
    Optional<Account> findCustomerAccountForUpdate(@Param("customerId") Long id,
                                                   @Param("accountNumber") String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Account a
            WHERE a.accountNumber = :accountNumber
            """)
    Optional<Account> findAccountForUpdate(@Param("accountNumber") String accountNumber);

    @Query("""
            SELECT a.id FROM Account a
            WHERE a.accountNumber IN :accountNumbers
            ORDER BY a.id ASC
            """)
    List<Long> findAccountIdsForTransfer(
            @Param("accountNumbers") Collection<String> accountNumbers);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Account a
            WHERE a.id = :id
            """)
    Optional<Account> findAccountByIdForUpdate(
            @Param("id") Long id);
}
