package Bankpulse.dto;

import Bankpulse.entity.Account;
import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String holderName,
        BigDecimal balance
) {
    public AccountResponse(Account account) {
        this(
                account.getId(),
                account.getHolderName(),
                account.getBalance()
        );
    }
}