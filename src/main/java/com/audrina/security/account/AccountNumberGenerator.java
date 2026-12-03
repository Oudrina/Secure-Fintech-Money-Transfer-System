package com.audrina.security.account;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateAccountNumber() {
        var minimum = 1_000_000_000L;
        var maximum = 9_000_000_000L;

//     Generate Exactly 10 digits.
        long number = minimum + secureRandom.nextLong(maximum - minimum);

        return String.valueOf(number);
    }
}
