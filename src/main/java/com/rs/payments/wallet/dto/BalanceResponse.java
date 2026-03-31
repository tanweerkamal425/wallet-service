package com.rs.payments.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@Schema(description = "Response for wallet balance inquiry")
public class BalanceResponse {
    @Schema(description = "Wallet ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID walletId;
    
    @Schema(description = "Current balance", example = "1500.00")
    private BigDecimal balance;
}
