package br.com.cambiocrypto.coingecko;

import br.com.cambiocrypto.coingecko.dto.CoinListItem;
import br.com.cambiocrypto.common.exception.ExternalApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Cliente HTTP da API pública do CoinGecko. Encapsula as chamadas REST e
 * traduz qualquer falha de comunicação ou resposta de erro em
 * {@link ExternalApiException}.
 */
@Component
public class CoinGeckoClient {

    private static final Logger log = LoggerFactory.getLogger(CoinGeckoClient.class);

    /** Tipo de retorno de /simple/price: mapa cripto -> (moeda -> preço). */
    private static final ParameterizedTypeReference<Map<String, Map<String, BigDecimal>>> PRICE_TYPE =
            new ParameterizedTypeReference<>() {
            };
    /** Tipo de retorno de /coins/list: lista de criptomoedas. */
    private static final ParameterizedTypeReference<List<CoinListItem>> LIST_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public CoinGeckoClient(@Qualifier("coinGeckoRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Consulta o preço atual de uma ou mais criptomoedas em uma ou mais moedas
     * (endpoint {@code /simple/price} do CoinGecko).
     *
     * @param ids          identificadores das criptomoedas (ex.: "bitcoin")
     * @param vsCurrencies moedas de cotação (ex.: "brl", "usd")
     * @return mapa cripto -> (moeda -> preço)
     * @throws ExternalApiException se o CoinGecko responder erro ou estiver indisponível
     */
    public Map<String, Map<String, BigDecimal>> getPrices(List<String> ids, List<String> vsCurrencies) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("Parâmetro 'ids' é obrigatório");
        }
        if (vsCurrencies == null || vsCurrencies.isEmpty()) {
            throw new IllegalArgumentException("Parâmetro 'vsCurrencies' é obrigatório");
        }
        log.debug("Chamando CoinGecko /simple/price - ids={}, vs_currencies={}", ids, vsCurrencies);
        try {
            return restClient.get()
                    .uri(uri -> uri.path("/simple/price")
                            .queryParam("ids", String.join(",", ids))
                            .queryParam("vs_currencies", String.join(",", vsCurrencies))
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw new ExternalApiException(
                                "CoinGecko respondeu com status %s para /simple/price".formatted(res.getStatusCode()));
                    })
                    .body(PRICE_TYPE);
        } catch (RestClientException ex) {
            throw new ExternalApiException("Falha ao consultar /simple/price no CoinGecko", ex);
        }
    }

    /**
     * Lista todas as criptomoedas conhecidas pelo CoinGecko (endpoint
     * {@code /coins/list}).
     *
     * @return lista de criptomoedas (id, símbolo e nome)
     * @throws ExternalApiException se o CoinGecko responder erro ou estiver indisponível
     */
    public List<CoinListItem> listCoins() {
        log.debug("Chamando CoinGecko /coins/list");
        try {
            return restClient.get()
                    .uri("/coins/list")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw new ExternalApiException(
                                "CoinGecko respondeu com status %s para /coins/list".formatted(res.getStatusCode()));
                    })
                    .body(LIST_TYPE);
        } catch (RestClientException ex) {
            throw new ExternalApiException("Falha ao consultar /coins/list no CoinGecko", ex);
        }
    }
}
