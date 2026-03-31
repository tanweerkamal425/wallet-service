package com.rs.payments.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Schema(description = "Request to transfer funds between wallets")
public class TransferRequest {
    @NotNull
    @Schema(description = "Source wallet ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID fromWalletId;
    
    @NotNull
    @Schema(description = "Destination wallet ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID toWalletId;
    
    @NotNull
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Schema(description = "Amount to transfer", example = "50.00")
    private BigDecimal amount;
}
