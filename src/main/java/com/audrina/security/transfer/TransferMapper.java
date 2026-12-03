package com.audrina.security.transfer;

import org.springframework.stereotype.Component;

@Component
public class TransferMapper {


    public TransferResponse toResponse(Transfer transfer) {

        return new TransferResponse(
                transfer.getSourceAccount().getAccountNumber(),
                transfer.getDestinationAccount().getAccountNumber(),
                transfer.getAmount(),
                transfer.getReference(),
                transfer.getCurrency(),
                transfer.getDescription(),
                transfer.getStatus(),
                transfer.getCreatedAt()

        );

    }

}
