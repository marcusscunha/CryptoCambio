package br.com.cambiocrypto.coingecko;

import br.com.cambiocrypto.coingecko.dto.CoinListItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Serviço de cotações. Faz a ponte entre o controlador e o
 * {@link CoinGeckoClient}, normalizando os parâmetros de entrada.
 */
@Service
public class QuoteService {

    private static final Logger log = LoggerFactory.getLogger(QuoteService.class);

    private final CoinGeckoClient client;

    public QuoteService(CoinGeckoClient client) {
        this.client = client;
    }

    /**
     * Obtém a cotação atual das criptomoedas informadas. Os identificadores e
     * as moedas são normalizados (sem espaços, em minúsculas) antes da consulta.
     *
     * @param ids          identificadores das criptomoedas
     * @param vsCurrencies moedas de cotação
     * @return mapa cripto -> (moeda -> preço)
     */
    public Map<String, Map<String, BigDecimal>> getPrices(List<String> ids, List<String> vsCurrencies) {
        log.info("Consultando cotações no CoinGecko - ids={}, moedas={}", ids, vsCurrencies);
        return client.getPrices(
                ids.stream().map(String::trim).map(String::toLowerCase).toList(),
                vsCurrencies.stream().map(String::trim).map(String::toLowerCase).toList());
    }

    /**
     * Lista todas as criptomoedas disponíveis no CoinGecko.
     *
     * @return lista de criptomoedas
     */
    public List<CoinListItem> listCoins() {
        log.info("Consultando a lista de criptomoedas do CoinGecko");
        return client.listCoins();
    }
}
