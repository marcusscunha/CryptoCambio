package br.com.cambiocrypto.transaction.dto;

import br.com.cambiocrypto.transaction.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO de entrada usado na criação (POST) e na substituição total (PUT) de
 * uma transação. Todos os campos são obrigatórios e validados por Bean
 * Validation antes de chegar ao controlador.
 */
@Schema(description = "Dados para criar/substituir uma transação de câmbio")
public record TransactionRequest(

        @NotNull
        @Schema(example = "BUY", description = "BUY ou SELL")
        TransactionType type,

        @NotBlank
        @Size(max = 60)
        @Schema(example = "bitcoin", description = "ID da criptomoeda no CoinGecko")
        String cryptoId,

        @NotBlank
        @Size(max = 20)
        @Schema(example = "BTC")
        String cryptoSymbol,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false, message = "cryptoAmount deve ser maior que zero")
        @Digits(integer = 20, fraction = 18)
        @Schema(example = "0.01234567")
        BigDecimal cryptoAmount,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$", message = "fiatCurrency deve ser código ISO 4217 (3 letras maiúsculas)")
        @Schema(example = "BRL")
        String fiatCurrency,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false, message = "fiatAmount deve ser maior que zero")
        @Digits(integer = 15, fraction = 4)
        @Schema(example = "1500.00")
        BigDecimal fiatAmount,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false, message = "unitPrice deve ser maior que zero")
        @Digits(integer = 11, fraction = 8)
        @Schema(example = "121500.50")
        BigDecimal unitPrice,

        @NotNull
        @PastOrPresent
        @Schema(example = "2026-05-14T15:30:00Z")
        Instant transactionDate,

        @Size(max = 500)
        @Schema(example = "Compra parcial após queda")
        String notes
) {
}
