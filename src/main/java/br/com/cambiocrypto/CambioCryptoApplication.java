package br.com.cambiocrypto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação Câmbio Crypto.
 *
 * <p>O método {@code main} inicia o Spring Boot, que sobe o servidor web
 * embutido e faz o component scan a partir deste pacote.
 */
@SpringBootApplication
public class CambioCryptoApplication {

    /**
     * Ponto de entrada da aplicação.
     *
     * @param args argumentos de linha de comando
     */
    public static void main(String[] args) {
        SpringApplication.run(CambioCryptoApplication.class, args);
    }
}
