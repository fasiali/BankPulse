package Bankpulse.service;

import Bankpulse.entity.Account;
import Bankpulse.entity.Transaction;
import Bankpulse.entity.TransactionType;
import Bankpulse.exception.AccountNotFoundException;
import Bankpulse.exception.InsufficientFundsException;
import Bankpulse.repository.AccountRepository;
import Bankpulse.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private static final BigDecimal MAX_BALANCE =
            new BigDecimal("99999999999999999.99");

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // Create account
    public Account createAccount(String holderName) {

        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException(
                    "Holder name cannot be empty");
        }

        Account account = new Account(
                holderName, BigDecimal.ZERO
        );

        return accountRepository.save(account);
    }

    // Get all accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Find account by ID
    public Account getAccountById(Long id) {

        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account with ID " + id + " not found"));
    }

    // Deposit
    @Transactional
    public Account deposit(Long id, BigDecimal amount) {

        Account account = getAccountById(id);

        validateAmount(amount);

        BigDecimal newBalance =
                account.getBalance().add(amount);

        validateBalance(newBalance);

        account.setBalance(newBalance);

        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                amount,
                account
        );

        transactionRepository.save(transaction);

        return accountRepository.save(account);
    }

    // Withdraw
    @Transactional
    public Account withdraw(Long id, BigDecimal amount) {

        Account account = getAccountById(id);

        validateAmount(amount);

        if (amount.compareTo(account.getBalance()) > 0) {
            throw new InsufficientFundsException(
                    "Insufficient balance");
        }

        account.setBalance(
                account.getBalance().subtract(amount)
        );

        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                amount,
                account
        );

        transactionRepository.save(transaction);

        return accountRepository.save(account);
    }

    // Transfer funds
    @Transactional
    public Account transfer(
            Long fromId,
            Long toId,
            BigDecimal amount) {

        validateAmount(amount);

        if (toId == null) {
            throw new IllegalArgumentException(
                    "Receiver account ID is required");
        }

        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account");
        }

        Account sender = getAccountById(fromId);
        Account receiver = getAccountById(toId);

        if (amount.compareTo(sender.getBalance()) > 0) {
            throw new InsufficientFundsException(
                    "Insufficient balance");
        }

        BigDecimal receiverBalance =
                receiver.getBalance().add(amount);

        validateBalance(receiverBalance);

        sender.setBalance(
                sender.getBalance().subtract(amount)
        );

        receiver.setBalance(receiverBalance);

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction outgoing = new Transaction(
                TransactionType.TRANSFER_OUT,
                amount,
                sender
        );

        Transaction incoming = new Transaction(
                TransactionType.TRANSFER_IN,
                amount,
                receiver
        );

        transactionRepository.save(outgoing);
        transactionRepository.save(incoming);

        return sender;
    }

    // Retrieve transaction history
    public List<Transaction> getTransactions(Long id) {

        getAccountById(id);

        return transactionRepository.findByAccount_Id(id);
    }

    // Retrieve balance
    public BigDecimal getBalance(Long id) {

        Account account = getAccountById(id);

        return account.getBalance();
    }

    // Validate amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than 2 decimal places");
        }

        if (amount.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException(
                    "Amount exceeds the allowed limit");
        }
    }

    // Validate maximum balance
    private void validateBalance(BigDecimal balance) {

        if (balance.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException(
                    "Balance exceeds the allowed limit");
        }
    }
}