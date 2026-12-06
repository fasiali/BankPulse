package Bankpulse.dto;

import Bankpulse.entity.Transaction;
import Bankpulse.entity.TransactionType;

import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        TransactionType type,
        double amount,
        LocalDateTime timestamp
) {
    public TransactionResponse(Transaction transaction) {
        this(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getTimestamp()
        );
    }
}