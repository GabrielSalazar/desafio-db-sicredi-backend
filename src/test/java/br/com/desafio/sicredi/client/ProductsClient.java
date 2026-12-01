package br.com.desafio.sicredi.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Client do recurso /products: uma chamada por endpoint.
 * Os testes dizem "o que" validar; aqui fica "como" cada requisição é feita.
 */
public class ProductsClient {

    private static final String BASE_URI = "https://dummyjson.com";
    private static final String PRODUCTS = "/products";
    private static final String PRODUCT_BY_ID = "/products/{id}";
    private static final String SEARCH = "/products/search";
    private static final String ADD = "/products/add";

    /** GET /products?limit=&skip= - listagem paginada. */
    public Response list(int limit, int skip) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured()) // anexa request/response no relatório Allure
                .queryParam("limit", limit)
                .queryParam("skip", skip)
                .when().get(PRODUCTS);
    }

    /** GET /products/{id} - detalhe de um produto. */
    public Response findById(int id) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .pathParam("id", id)
                .when().get(PRODUCT_BY_ID);
    }

    /** GET /products/search?q= - busca por texto. */
    public Response search(String query) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .queryParam("q", query)
                .when().get(SEARCH);
    }

    /** POST /products/add - cadastra um produto (a API simula, não persiste). */
    public Response create(Map<String, Object> product) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON) // o Map do body é serializado como JSON
                .body(product)
                .when().post(ADD);
    }

    /** PUT /products/{id} - substitui o produto. */
    public Response replace(int id, Map<String, Object> product) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .pathParam("id", id)
                .body(product)
                .when().put(PRODUCT_BY_ID);
    }

    /** PATCH /products/{id} - altera apenas os campos enviados. */
    public Response update(int id, Map<String, Object> fields) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .pathParam("id", id)
                .body(fields)
                .when().patch(PRODUCT_BY_ID);
    }

    /** DELETE /products/{id} - remove o produto. */
    public Response delete(int id) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .pathParam("id", id)
                .when().delete(PRODUCT_BY_ID);
    }
}
