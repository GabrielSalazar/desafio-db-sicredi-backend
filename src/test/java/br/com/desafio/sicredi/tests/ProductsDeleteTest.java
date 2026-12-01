package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.ProductsClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

@DisplayName("DELETE /products/{id} - remoção de produto")
class ProductsDeleteTest {

    private static final int PRODUCT_ID = 1;

    @Test
    @DisplayName("CT-16 - Remove o produto e sinaliza isDeleted com data de remoção")
    void shouldDeleteProduct() {
        new ProductsClient().delete(PRODUCT_ID)
                .then()
                .statusCode(200)
                .body("id", equalTo(PRODUCT_ID))
                .body("isDeleted", is(true)) // exclusão lógica simulada pela API
                .body("deletedOn", not(emptyOrNullString()));
    }
}
