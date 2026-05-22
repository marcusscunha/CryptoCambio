package br.com.cambiocrypto.coingecko;

import br.com.cambiocrypto.coingecko.dto.CoinListItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST que expõe as consultas ao CoinGecko (cotações e lista de
 * criptomoedas). Funciona como um proxy: apenas repassa as chamadas ao
 * {@link QuoteService}.
 */
@RestController
@RequestMapping(produces = "application/json")
@Tag(name = "Quotes (CoinGecko)", description = "Proxy para a API pública do CoinGecko")
public class QuoteController {

    private final QuoteService service;

    public QuoteController(QuoteService service) {
        this.service = service;
    }

    /**
     * GET /quotes — cotação atual de criptomoedas em moedas fiduciárias.
     *
     * @param ids          IDs das criptomoedas (ex.: bitcoin,ethereum)
     * @param vsCurrencies moedas de cotação (ex.: brl,usd)
     * @return mapa cripto -> (moeda -> preço)
     */
    @GetMapping("/quotes")
    @Operation(summary = "Cotação atual de uma ou mais criptomoedas em uma ou mais moedas fiat",
            description = "Repassa para o endpoint /simple/price do CoinGecko.")
    public Map<String, Map<String, BigDecimal>> quotes(
            @Parameter(description = "IDs das criptomoedas separados por vírgula (ex: bitcoin,ethereum)", required = true)
            @RequestParam List<String> ids,
            @Parameter(description = "Códigos das moedas separados por vírgula (ex: brl,usd)", required = true)
            @RequestParam List<String> vsCurrencies) {
        return service.getPrices(ids, vsCurrencies);
    }

    /**
     * GET /coins — lista todas as criptomoedas disponíveis no CoinGecko.
     *
     * @return lista de criptomoedas (pode ser grande, ~13 mil itens)
     */
    @GetMapping("/coins")
    @Operation(summary = "Lista todas as criptomoedas disponíveis no CoinGecko",
            description = "Repassa para o endpoint /coins/list. Resposta pode ser grande (~13 mil itens).")
    public List<CoinListItem> coins() {
        return service.listCoins();
    }
}
