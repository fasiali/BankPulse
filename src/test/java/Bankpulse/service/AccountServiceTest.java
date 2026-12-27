package Bankpulse.service;

import Bankpulse.entity.Account;
import Bankpulse.entity.Transaction;
import Bankpulse.exception.AccountNotFoundException;
import Bankpulse.exception.InsufficientFundsException;
import Bankpulse.repository.AccountRepository;
import Bankpulse.repository.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    // Test 1: Successful deposit
    @Test
    void testSuccessfulDeposit() {

        Account account = new Account(
                "Rahul", new BigDecimal("1000.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        Account result = accountService.deposit(
                1L, new BigDecimal("500.00"));

        assertEquals(
                0, new BigDecimal("1500.00")
                        .compareTo(result.getBalance()));

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    // Test 2: Successful withdrawal
    @Test
    void testSuccessfulWithdrawal() {

        Account account = new Account(
                "Rahul", new BigDecimal("1000.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        Account result = accountService.withdraw(
                1L, new BigDecimal("300.00"));

        assertEquals(
                0, new BigDecimal("700.00")
                        .compareTo(result.getBalance()));

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    // Test 3: Insufficient funds
    @Test
    void testInsufficientFunds() {

        Account account = new Account(
                "Rahul", new BigDecimal("1000.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        assertThrows(
                InsufficientFundsException.class,
                () -> accountService.withdraw(
                        1L, new BigDecimal("2000.00")));

        assertEquals(
                0, new BigDecimal("1000.00")
                        .compareTo(account.getBalance()));

        verify(accountRepository, never())
                .save(any(Account.class));

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    // Test 4: Missing account
    @Test
    void testDepositToMissingAccount() {

        when(accountRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                AccountNotFoundException.class,
                () -> accountService.deposit(
                        999L, new BigDecimal("500.00")));

        verify(accountRepository, never())
                .save(any(Account.class));

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    // Test 5: Successful transfer
    @Test
    void testSuccessfulTransfer() {

        Account sender = new Account(
                "Rahul", new BigDecimal("5000.00"));

        Account receiver = new Account(
                "Ravi", new BigDecimal("2000.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sender));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.of(receiver));

        accountService.transfer(
                1L, 2L, new BigDecimal("1000.00"));

        assertEquals(
                0, new BigDecimal("4000.00")
                        .compareTo(sender.getBalance()));

        assertEquals(
                0, new BigDecimal("3000.00")
                        .compareTo(receiver.getBalance()));

        verify(accountRepository).save(sender);
        verify(accountRepository).save(receiver);

        verify(transactionRepository, times(2))
                .save(any(Transaction.class));
    }

    // Test 6: Negative deposit
    @Test
    void testNegativeDeposit() {

        Account account = new Account(
                "Rahul", new BigDecimal("1000.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        assertThrows(
                IllegalArgumentException.class,
                () -> accountService.deposit(
                        1L, new BigDecimal("-500.00")));

        assertEquals(
                0, new BigDecimal("1000.00")
                        .compareTo(account.getBalance()));

        verify(accountRepository, never())
                .save(any(Account.class));

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    // Test 7: Retrieve balance
    @Test
    void testGetBalance() {

        Account account = new Account(
                "Rahul", new BigDecimal("2500.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        BigDecimal balance = accountService.getBalance(1L);

        assertEquals(
                0, new BigDecimal("2500.00")
                        .compareTo(balance));

        verify(accountRepository).findById(1L);
    }

    // Test 8: Decimal precision
    @Test
    void testDecimalPrecision() {

        Account account = new Account(
                "Rahul", new BigDecimal("0.10"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        Account result = accountService.deposit(
                1L, new BigDecimal("0.20"));

        assertEquals(
                0, new BigDecimal("0.30")
                        .compareTo(result.getBalance()));

        verify(transactionRepository).save(any(Transaction.class));
    }

    // Test 9: Excessive decimal places
    @Test
    void testInvalidDecimalPlaces() {

        Account account = new Account(
                "Rahul", new BigDecimal("1000.00"));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        assertThrows(
                IllegalArgumentException.class,
                () -> accountService.deposit(
                        1L, new BigDecimal("500.256")));

        assertEquals(
                0, new BigDecimal("1000.00")
                        .compareTo(account.getBalance()));

        verify(accountRepository, never())
                .save(any(Account.class));

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }
}