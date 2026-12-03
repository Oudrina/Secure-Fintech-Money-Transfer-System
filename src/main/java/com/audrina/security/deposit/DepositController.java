package com.audrina.security.deposit;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/deposit")
@RequiredArgsConstructor
public class DepositController {
    private final DepositService depositService;

    @PostMapping
    public ResponseEntity<DepositResponse> createDeposit(@Valid @RequestBody DepositRequest request){
        return   new ResponseEntity<>(depositService.createDeposit(request), HttpStatus.CREATED);
    }
}
