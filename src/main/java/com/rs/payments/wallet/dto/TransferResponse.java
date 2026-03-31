package com.rs.payments.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@Schema(description = "Response for a transfer transaction")
public class TransferResponse {
    @Schema(description = "Transfer transaction ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID transactionId;
    
    @Schema(description = "Source wallet ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID fromWalletId;
    
    @Schema(description = "Destination wallet ID", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID toWalletId;
    
    @Schema(description = "Amount transferred", example = "50.00")
    private BigDecimal amount;
    
    @Schema(description = "Timestamp of transfer", example = "2024-01-01T12:00:00")
    private LocalDateTime timestamp;
    
    @Schema(description = "Status of transfer", example = "SUCCESS")
    private String status;
}
