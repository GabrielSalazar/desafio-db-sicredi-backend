package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.ProductsClient;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;

@DisplayName("GET /products - consulta de produtos")
class ProductsGetTest {

    private static final int PAGE_SIZE = 5;
    private static final int SKIP = 10;
    private static final int EXISTING_ID = 1;
    private static final int NON_EXISTING_ID = 99_999;
    private static final String SEARCH_TERM = "phone";
    /** limit=0: a API devolve o catálogo inteiro, sem paginação. */
    private static final int ALL = 0;
    /** GPath: estoques dos produtos com um dado status de disponibilidade. */
    private static final String STOCK_BY_STATUS = "products.findAll { it.availabilityStatus == '%s' }.stock";

    private final ProductsClient client = new ProductsClient();

    @Test
    @DisplayName("CT-09 - Lista produtos respeitando a paginação (limit/skip)")
    void shouldListProductsWithPagination() {
        client.list(PAGE_SIZE, SKIP)
                .then()
                .statusCode(200)
                .body("products", hasSize(PAGE_SIZE))
                .body("limit", equalTo(PAGE_SIZE))
                .body("skip", equalTo(SKIP))
                .body("total", greaterThan(PAGE_SIZE))
                // com skip=10, o primeiro item da página é o produto de id 11
                .body("products[0].id", equalTo(SKIP + 1));
    }

    @Test
    @DisplayName("CT-10 - Busca um produto existente pelo id")
    void shouldFindProductById() {
        // O RestAssured reporta juntas todas as validações que falharem, não só a primeira
        client.findById(EXISTING_ID)
                .then()
                .statusCode(200)
                .body("id", equalTo(EXISTING_ID))
                .body("title", not(blankOrNullString()))
                .body("price", greaterThan(0f)); // JsonPath lê decimais como float
    }

    @Test
    @DisplayName("CT-11 - Busca por texto retorna apenas produtos relacionados ao termo")
    void shouldSearchProducts() {
        client.search(SEARCH_TERM)
                .then()
                .statusCode(200)
                .body("products", not(empty()))
                // GPath: filtra os itens SEM o termo no título nem na descrição; a lista deve ficar vazia
                .body("products.findAll { !(it.title.toLowerCase().contains('" + SEARCH_TERM + "') "
                        + "|| it.description.toLowerCase().contains('" + SEARCH_TERM + "')) }", empty());
    }

    @Test
    @DisplayName("CT-12 - Produto inexistente retorna 404 com mensagem")
    void shouldReturnNotFoundForUnknownId() {
        client.findById(NON_EXISTING_ID)
                .then()
                .statusCode(404)
                .body("message", equalTo("Product with id '" + NON_EXISTING_ID + "' not found"));
    }

    @Test
    @Disabled("BUG-07: o mesmo estoque aparece como 'Low Stock' e como 'In Stock'")
    @DisplayName("BUG-07 - availabilityStatus é coerente com o estoque em todo o catálogo")
    void shouldHaveAvailabilityConsistentWithStock() {
        JsonPath catalog = client.list(ALL, 0)
                .then()
                .statusCode(200)
                .extract().jsonPath();
        List<Integer> lowStock = catalog.getList(String.format(STOCK_BY_STATUS, "Low Stock"), Integer.class);
        List<Integer> inStock = catalog.getList(String.format(STOCK_BY_STATUS, "In Stock"), Integer.class);

        // Todo produto "Low Stock" deve ter estoque menor que qualquer produto "In Stock"
        assertThat("maior estoque 'Low Stock' x menor estoque 'In Stock'",
                Collections.max(lowStock), lessThan(Collections.min(inStock)));
    }
}
