package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.ProductsClient;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("PATCH /products/{id} - atualização parcial de produto")
class ProductsPatchTest {

    private static final int PRODUCT_ID = 1;
    private static final String NEW_TITLE = "Título alterado via PATCH";

    private final ProductsClient client = new ProductsClient();

    @Test
    @DisplayName("CT-15 - Altera somente o título e mantém os demais campos")
    void shouldUpdateOnlyTitle() {
        // Arrange: estado atual, para comparar o que NÃO deveria mudar
        JsonPath original = client.findById(PRODUCT_ID)
                .then().statusCode(200)
                .extract().jsonPath();

        // Act: envia apenas o título
        JsonPath updated = client.update(PRODUCT_ID, Map.of("title", NEW_TITLE))
                .then().statusCode(200)
                .extract().jsonPath();

        // Assert: só o título muda
        assertAll(
                () -> assertEquals(NEW_TITLE, updated.getString("title")),
                () -> assertEquals(original.getInt("id"), updated.getInt("id")),
                () -> assertEquals(original.getString("description"), updated.getString("description")),
                () -> assertEquals(original.getDouble("price"), updated.getDouble("price")),
                () -> assertEquals(original.getString("category"), updated.getString("category"))
        );
    }
}
