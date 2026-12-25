package Bankpulse.service;

import Bankpulse.entity.Account;
import Bankpulse.entity.Transaction;
import Bankpulse.repository.AccountRepository;
import Bankpulse.repository.TransactionRepository;
import Bankpulse.exception.AccountNotFoundException;
import Bankpulse.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @Test
    void testSuccessfulDeposit() {

        // Arrange
        Account account = new Account("Rahul", 1000.0);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        // Act
        Account result = accountService.deposit(1L, 500.0);

        // Assert
        assertEquals(1500.0, result.getBalance(), 0.001);

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void testSuccessfulWithdrawal() {

        // Arrange
        Account account = new Account("Rahul", 1000.0);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        // Act
        Account result = accountService.withdraw(1L, 300.0);

        // Assert
        assertEquals(700.0, result.getBalance(), 0.001);

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void testInsufficientFunds() {

        // Arrange
        Account account = new Account("Rahul", 1000.0);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act and Assert
        assertThrows(
                InsufficientFundsException.class,
                () -> accountService.withdraw(1L, 2000.0)
        );

        assertEquals(1000.0, account.getBalance(), 0.001);

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testDepositToMissingAccount() {

        // Arrange
        when(accountRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(
                AccountNotFoundException.class,
                () -> accountService.deposit(999L, 500.0)
        );

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testSuccessfulTransfer() {

        // Arrange
        Account sender = new Account("Rahul", 5000.0);
        Account receiver = new Account("Ravi", 2000.0);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(sender));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.of(receiver));

        // Act
        accountService.transfer(1L, 2L, 1000.0);

        // Assert
        assertEquals(4000.0, sender.getBalance(), 0.001);
        assertEquals(3000.0, receiver.getBalance(), 0.001);

        verify(accountRepository).save(sender);
        verify(accountRepository).save(receiver);

        verify(transactionRepository, times(2))
                .save(any(Transaction.class));
    }

    @Test
    void testNegativeDeposit() {

        // Arrange
        Account account = new Account("Rahul", 1000.0);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> accountService.deposit(1L, -500.0)
        );

        assertEquals(1000.0, account.getBalance(), 0.001);

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testGetBalance() {

        // Arrange
        Account account = new Account("Rahul", 2500.0);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        double balance = accountService.getBalance(1L);

        // Assert
        assertEquals(2500.0, balance, 0.001);

        verify(accountRepository).findById(1L);
    }
}