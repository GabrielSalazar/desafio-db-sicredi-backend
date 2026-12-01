package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.ProductsClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("PUT /products/{id} - substituição de produto")
class ProductsPutTest {

    private static final int PRODUCT_ID = 1;
    private static final String TITLE = "Produto substituído";
    private static final String DESCRIPTION = "Descrição substituída";
    // preço com casas decimais de propósito: a API devolve "10.0" como inteiro "10",
    // o que quebraria a comparação de tipo no JsonPath
    private static final double PRICE = 19.9;
    private static final String CATEGORY = "groceries";

    @Test
    @DisplayName("CT-14 - Substitui o produto e devolve os campos enviados")
    void shouldReplaceProduct() {
        Map<String, Object> replacement = Map.of(
                "title", TITLE,
                "description", DESCRIPTION,
                "price", PRICE,
                "category", CATEGORY);

        // Divergência conhecida: a API mantém na resposta os campos NÃO enviados (stock, rating,
        // images...), como um PATCH. Por isso validamos só os campos enviados.
        new ProductsClient().replace(PRODUCT_ID, replacement)
                .then()
                .statusCode(200)
                .body("id", equalTo(PRODUCT_ID))
                .body("title", equalTo(TITLE))
                .body("description", equalTo(DESCRIPTION))
                .body("price", equalTo((float) PRICE))
                .body("category", equalTo(CATEGORY));
    }
}
