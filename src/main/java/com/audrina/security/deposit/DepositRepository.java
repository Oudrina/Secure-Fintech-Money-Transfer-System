package com.audrina.security.deposit;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DepositRepository  extends JpaRepository<Deposit, Long> {
}
