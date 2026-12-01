package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.ProductsClient;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("POST /products/add - cadastro de produto")
class ProductsPostTest {

    private static final String TITLE = "Teclado mecânico";
    private static final String DESCRIPTION = "Switch azul, ABNT2";
    private static final double PRICE = 349.90;
    private static final String CATEGORY = "accessories";

    @Test
    @DisplayName("CT-13 - Cadastra um produto (201) e devolve os dados enviados com id gerado")
    void shouldCreateProduct() {
        Map<String, Object> newProduct = Map.of(
                "title", TITLE,
                "description", DESCRIPTION,
                "price", PRICE,
                "category", CATEGORY);

        // A API é simulada: o produto não é persistido, então não buscamos ele depois
        new ProductsClient().create(newProduct)
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo(TITLE))
                .body("description", equalTo(DESCRIPTION))
                .body("price", equalTo((float) PRICE)) // JsonPath lê decimais como float
                .body("category", equalTo(CATEGORY));
    }

    @Test
    @Disabled("BUG-08: a API aceita body vazio ou com valores inválidos e responde 201")
    @DisplayName("BUG-08 - Cadastro sem os dados do produto é recusado com 400")
    void shouldRejectProductWithoutData() {
        new ProductsClient().create(Map.of())
                .then()
                .statusCode(400);
    }
}
