package com.audrina.security.withdraw;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/withdraw")
@RequiredArgsConstructor
@Slf4j
public class WithdrawController {
    private final WithdrawService withdrawService;

    @PostMapping
    public ResponseEntity<WithdrawResponseDTO> withdraw(@RequestBody @Valid WithdrawRequestDTO request) {
        log.info("withdraw {}", request);
        return new ResponseEntity<>(withdrawService.withdrawal(request), HttpStatus.OK);


    }
}
