package br.com.cambiocrypto.coingecko.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO que representa um item da lista de criptomoedas do CoinGecko,
 * retornado pelo endpoint {@code /coins}.
 */
@Schema(description = "Item da lista de criptomoedas do CoinGecko")
public record CoinListItem(
        @Schema(example = "bitcoin") String id,
        @Schema(example = "btc") String symbol,
        @Schema(example = "Bitcoin") String name
) {
}
