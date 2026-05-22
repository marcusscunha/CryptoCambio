package br.com.cambiocrypto.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Configuração do cliente HTTP ({@link RestClient}) usado para consumir a
 * API pública do CoinGecko.
 */
@Configuration
public class RestClientConfig {

    /**
     * Aplica timeouts de conexão e de leitura a todos os {@link RestClient}
     * construídos pela aplicação.
     *
     * @param connectMs timeout de conexão, em milissegundos
     * @param readMs    timeout de leitura, em milissegundos
     * @return o customizador aplicado ao builder de RestClient
     */
    @Bean
    RestClientCustomizer restClientTimeouts(
            @Value("${coingecko.connect-timeout-ms:5000}") long connectMs,
            @Value("${coingecko.read-timeout-ms:10000}") long readMs) {
        return builder -> builder.requestFactory(buildRequestFactory(connectMs, readMs));
    }

    /**
     * Cria o {@link RestClient} dedicado ao CoinGecko, já com a URL base e os
     * headers padrão configurados.
     *
     * @param builder builder de RestClient fornecido pelo Spring
     * @param baseUrl URL base da API do CoinGecko
     * @return o RestClient pronto para uso
     */
    @Bean(name = "coinGeckoRestClient")
    RestClient coinGeckoRestClient(
            RestClient.Builder builder,
            @Value("${coingecko.base-url}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("Accept", "application/json")
                .defaultHeader("User-Agent", "cambio-crypto/0.0.1")
                .build();
    }

    /** Constrói a fábrica de requisições HTTP com os timeouts informados. */
    private SimpleClientHttpRequestFactory buildRequestFactory(long connectMs, long readMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectMs));
        factory.setReadTimeout(Duration.ofMillis(readMs));
        return factory;
    }
}
