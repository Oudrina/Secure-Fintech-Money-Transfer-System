package com.audrina.security.account;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("accounts")
@RequiredArgsConstructor

public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<String> createAccount(@Valid @RequestBody AccountRequest accountRequest) {
         accountService.createAccount(accountRequest);
         return  new ResponseEntity<>("Account Created successfully", HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse> >getCustomerAccounts() {
        return  new ResponseEntity<>( accountService.getCustomerAccounts(), HttpStatus.OK);

    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getCustomerAccountByAccountNumber(@PathVariable String accountNumber) {
        return  new ResponseEntity<>( accountService.getCustomerAccountByAccountNumber(accountNumber)
                , HttpStatus.OK);
    }




}
