package br.com.desafio.sicredi.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Client do recurso /users.
 * Segundo a documentação, é daqui que saem as credenciais usadas no login.
 */
public class UsersClient {

    private static final String BASE_URI = "https://dummyjson.com";
    private static final String USERS = "/users";

    /** limit=0 é o parâmetro da API para devolver todos os registros sem paginação. */
    private static final int ALL = 0;

    /** GET /users - primeira página de usuários. */
    public Response list() {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured()) // anexa request/response no relatório Allure
                .when().get(USERS);
    }

    /** GET /users?limit=0 - todos os usuários. */
    public Response listAll() {
        return given()
                .baseUri(BASE_URI)
                .filter(new AllureRestAssured())
                .queryParam("limit", ALL)
                .when().get(USERS);
    }
}
