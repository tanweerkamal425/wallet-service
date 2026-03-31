package com.rs.payments.wallet.service;

import java.math.BigDecimal;
import java.util.UUID;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.dto.TransferResponse;
import com.rs.payments.wallet.dto.BalanceResponse;

public interface WalletService {
    Wallet createWalletForUser(UUID userId);
    Wallet deposit(UUID walletId, BigDecimal amount);
    Wallet withdraw(UUID walletId, BigDecimal amount);
    TransferResponse transfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount);
    BalanceResponse getBalance(UUID walletId);
}