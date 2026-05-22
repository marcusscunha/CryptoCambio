package br.com.cambiocrypto.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação OpenAPI/Swagger da API.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Define os metadados (título, descrição, versão, contato e licença) que
     * aparecem no topo da página do Swagger UI.
     *
     * @return a definição OpenAPI da aplicação
     */
    @Bean
    public OpenAPI cambioCryptoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Câmbio Crypto API")
                        .description("API REST para registro de transações de câmbio cripto, integrada com CoinGecko.")
                        .version("v1")
                        .contact(new Contact().name("Câmbio Crypto").email("contato@cambio.crypto"))
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")));
    }
}
