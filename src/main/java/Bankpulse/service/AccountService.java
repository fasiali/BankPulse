package Bankpulse.service;

import Bankpulse.entity.Account;
import Bankpulse.entity.Transaction;
import Bankpulse.entity.TransactionType;
import Bankpulse.repository.AccountRepository;
import Bankpulse.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import Bankpulse.exception.AccountNotFoundException;
import Bankpulse.exception.InsufficientFundsException;

import java.util.List;

@Service
public class AccountService {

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

        Account account = new Account(holderName, 0.0);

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
                        new AccountNotFoundException("Account with ID " + id + " not found"));
    }

    // Deposit money
    @Transactional
    public Account deposit(Long id, double amount) {

        Account account = getAccountById(id);

        validateAmount(amount);

        account.setBalance(account.getBalance() + amount);

        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                amount,
                account
        );

        transactionRepository.save(transaction);

        return accountRepository.save(account);
    }

    // Withdraw money
    @Transactional
    public Account withdraw(Long id, double amount) {

        Account account = getAccountById(id);

        validateAmount(amount);

        if (amount > account.getBalance()) {
            throw new InsufficientFundsException("Insufficient balance");
        }

        account.setBalance(account.getBalance() - amount);

        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                amount,
                account
        );

        transactionRepository.save(transaction);

        return accountRepository.save(account);
    }

    // Get transaction history
    public List<Transaction> getTransactions(Long id) {

        getAccountById(id);

        return transactionRepository.findByAccount_Id(id);
    }

    // Validate transaction amount
    private void validateAmount(double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be positive and finite");
        }
    }

    @Transactional
    public Account transfer(Long fromId, Long toId, double amount) {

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

        if (amount > sender.getBalance()) {
            throw new InsufficientFundsException("Insufficient balance");
        }

        // Update balances
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        // Save both accounts
        accountRepository.save(sender);
        accountRepository.save(receiver);

        // Record sender's transaction
        Transaction outgoing = new Transaction(
                TransactionType.TRANSFER_OUT,
                amount,
                sender
        );

        // Record receiver's transaction
        Transaction incoming = new Transaction(
                TransactionType.TRANSFER_IN,
                amount,
                receiver
        );

        transactionRepository.save(outgoing);
        transactionRepository.save(incoming);

        return sender;
    }

    public double getBalance(Long id) {

        Account account = getAccountById(id);

        return account.getBalance();
    }
}
