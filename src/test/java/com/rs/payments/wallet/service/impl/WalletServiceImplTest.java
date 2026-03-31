package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.dto.BalanceResponse;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    @Test
    @DisplayName("Should create wallet for existing user")
    void shouldCreateWalletForExistingUser() {
        // Given
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        // The service saves the user, which cascades to wallet.
        // We mock save to return the user.
        when(userRepository.save(user)).thenReturn(user);

        // When
        Wallet result = walletService.createWalletForUser(userId);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getBalance());

        // Verify interactions
        verify(userRepository, times(1)).findById(userId); // Called twice due to second assert
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> walletService.createWalletForUser(userId));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should withdraw funds and decrease balance")
    void shouldWithdrawAndDecreaseBalance() {
        // Given
        UUID walletId = UUID.randomUUID();
        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(100.00));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(wallet)).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Wallet result = walletService.withdraw(walletId, BigDecimal.valueOf(30.00));

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(70.00), result.getBalance());
        verify(walletRepository, times(1)).findById(walletId);
        verify(walletRepository, times(1)).save(wallet);
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when insufficient balance")
    void shouldThrowExceptionWhenInsufficientBalance() {
        // Given
        UUID walletId = UUID.randomUUID();
        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(50.00));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> walletService.withdraw(walletId, BigDecimal.valueOf(100.00)));
        verify(walletRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when wallet not found for withdrawal")
    void shouldThrowExceptionWhenWalletNotFoundForWithdrawal() {
        // Given
        UUID walletId = UUID.randomUUID();
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> walletService.withdraw(walletId, BigDecimal.valueOf(50.00)));
        verify(walletRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should transfer funds between wallets successfully")
    void shouldTransferFundsSuccessfully() {
        // Given
        UUID fromWalletId = UUID.randomUUID();
        UUID toWalletId = UUID.randomUUID();
        BigDecimal amount = BigDecimal.valueOf(50.00);

        Wallet fromWallet = new Wallet();
        fromWallet.setId(fromWalletId);
        fromWallet.setBalance(BigDecimal.valueOf(100.00));

        Wallet toWallet = new Wallet();
        toWallet.setId(toWalletId);
        toWallet.setBalance(BigDecimal.valueOf(50.00));

        when(walletRepository.findById(fromWalletId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findById(toWalletId)).thenReturn(Optional.of(toWallet));
        when(walletRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(invocation -> {
            com.rs.payments.wallet.model.Transaction transaction = invocation.getArgument(0);
            transaction.setId(UUID.randomUUID());
            return transaction;
        });

        // When
        var response = walletService.transfer(fromWalletId, toWalletId, amount);

        // Then
        assertNotNull(response);
        assertEquals(fromWalletId, response.getFromWalletId());
        assertEquals(toWalletId, response.getToWalletId());
        assertEquals(amount, response.getAmount());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(BigDecimal.valueOf(50.00), fromWallet.getBalance());
        assertEquals(BigDecimal.valueOf(100.00), toWallet.getBalance());
        verify(walletRepository, times(2)).save(any());
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when source wallet not found for transfer")
    void shouldThrowExceptionWhenSourceWalletNotFound() {
        // Given
        UUID fromWalletId = UUID.randomUUID();
        UUID toWalletId = UUID.randomUUID();

        when(walletRepository.findById(fromWalletId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> walletService.transfer(fromWalletId, toWalletId, BigDecimal.valueOf(50.00)));
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when destination wallet not found for transfer")
    void shouldThrowExceptionWhenDestinationWalletNotFound() {
        // Given
        UUID fromWalletId = UUID.randomUUID();
        UUID toWalletId = UUID.randomUUID();

        Wallet fromWallet = new Wallet();
        fromWallet.setId(fromWalletId);
        fromWallet.setBalance(BigDecimal.valueOf(100.00));

        when(walletRepository.findById(fromWalletId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findById(toWalletId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> walletService.transfer(fromWalletId, toWalletId, BigDecimal.valueOf(50.00)));
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when insufficient balance for transfer")
    void shouldThrowExceptionWhenInsufficientBalanceForTransfer() {
        // Given
        UUID fromWalletId = UUID.randomUUID();
        UUID toWalletId = UUID.randomUUID();

        Wallet fromWallet = new Wallet();
        fromWallet.setId(fromWalletId);
        fromWallet.setBalance(BigDecimal.valueOf(30.00));

        Wallet toWallet = new Wallet();
        toWallet.setId(toWalletId);
        toWallet.setBalance(BigDecimal.valueOf(50.00));

        when(walletRepository.findById(fromWalletId)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findById(toWalletId)).thenReturn(Optional.of(toWallet));

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> walletService.transfer(fromWalletId, toWalletId, BigDecimal.valueOf(50.00)));
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should get wallet balance successfully")
    void shouldGetWalletBalanceSuccessfully() {
        // Given
        UUID walletId = UUID.randomUUID();
        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(1500.00));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        // When
        BalanceResponse response = walletService.getBalance(walletId);

        // Then
        assertNotNull(response);
        assertEquals(walletId, response.getWalletId());
        assertEquals(BigDecimal.valueOf(1500.00), response.getBalance());
        verify(walletRepository, times(1)).findById(walletId);
    }

    @Test
    @DisplayName("Should throw exception when wallet not found for balance inquiry")
    void shouldThrowExceptionWhenWalletNotFoundForBalance() {
        // Given
        UUID walletId = UUID.randomUUID();
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> walletService.getBalance(walletId));
        verify(walletRepository, times(1)).findById(walletId);
    }

    @Test
    @DisplayName("Should deposit funds and increase balance")
    void shouldDepositSuccessfully() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(100));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(wallet)).thenReturn(wallet);

        Wallet result = walletService.deposit(walletId, BigDecimal.valueOf(50));

        assertEquals(BigDecimal.valueOf(150), result.getBalance());

        verify(transactionRepository, times(1)).save(any());
        verify(walletRepository, times(1)).save(wallet);
    }

    @Test
    @DisplayName("Should throw exception when wallet not found for deposit")
    void shouldThrowWhenWalletNotFoundForDeposit() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> walletService.deposit(walletId, BigDecimal.valueOf(50)));

        verify(walletRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when transferring to same wallet")
    void shouldThrowWhenSameWalletTransfer() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(100));

        assertThrows(IllegalArgumentException.class,
                () -> walletService.transfer(walletId, walletId, BigDecimal.valueOf(50)));
    }
}
