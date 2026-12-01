package br.com.desafio.sicredi.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Client de autenticação: login e acesso ao recurso protegido /auth/products
 * (o único endpoint autenticado da documentação). Se o formato da autenticação mudar, o ajuste é feito só aqui.
 */
public class AuthClient {

    private static final String BASE_URI = "https://dummyjson.com";
    private static final String LOGIN = "/auth/login";
    private static final String PRODUCTS = "/auth/products";

    /** POST /auth/login - devolve a resposta crua, para testar sucesso e erro. */
    public Response login(String username, String password) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured()) // anexa request/response no relatório Allure
                .contentType(ContentType.JSON)   // o Map do body é serializado como JSON
                .body(Map.of("username", username, "password", password))
                .when().post(LOGIN);
    }

    /**
     * Atalho para os testes que só precisam estar autenticados: faz login e devolve o accessToken.
     * O login em si é validado no AuthTest; aqui basta garantir o 200 para não seguir sem token.
     */
    public String accessToken(String username, String password) {
        return login(username, password)
                .then().statusCode(200)
                .extract().path("accessToken");
    }

    /** GET /auth/products - lista protegida; o token vai no header Authorization (Bearer). */
    public Response products(String token) {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .header("Authorization", "Bearer " + token)
                .when().get(PRODUCTS);
    }

    /** GET /auth/products sem nenhum header de autenticação. */
    public Response productsWithoutToken() {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .when().get(PRODUCTS);
    }
}
