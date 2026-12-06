package Bankpulse.dto;

import Bankpulse.entity.Account;

public record AccountResponse(
        Long id,
        String holderName,
        double balance
) {
    public AccountResponse(Account account) {
        this(
                account.getId(),
                account.getHolderName(),
                account.getBalance()
        );
    }
}