package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.UsersClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DisplayName("GET /users - usuários para autenticação")
class UsersTest {

    /**
     * Campos de cada usuário no exemplo da documentação. "domain" fica de fora porque não existe
     * mais na API (divergência registrada no README).
     */
    private static final List<String> DOCUMENTED_FIELDS = List.of(
            "id", "firstName", "lastName", "maidenName", "age", "gender", "email", "phone",
            "username", "password", "birthDate", "image", "bloodGroup", "height", "weight",
            "eyeColor", "hair", "ip", "address", "macAddress", "university", "bank", "company",
            "ein", "ssn", "userAgent");

    private final UsersClient client = new UsersClient();

    @Test
    @DisplayName("CT-02 - Lista usuários com os campos documentados, incluindo username e password")
    void shouldListUsersWithDocumentedFields() {
        client.list()
                .then()
                .statusCode(200)
                .body("users", not(empty()))
                // GPath: as chaves de cada usuário devem incluir todos os campos documentados
                .body("users.collect { it.keySet() }",
                        everyItem(hasItems(DOCUMENTED_FIELDS.toArray(String[]::new))))
                // username e password são os campos críticos para o negócio (nota da documentação)
                .body("users.username", everyItem(not(emptyOrNullString())))
                .body("users.password", everyItem(not(emptyOrNullString())));
    }

    @Test
    @DisplayName("CT-03 - Usernames são únicos entre todos os usuários (login sem ambiguidade)")
    void shouldHaveUniqueUsernames() {
        List<String> usernames = client.listAll()
                .then()
                .statusCode(200)
                .extract().jsonPath().getList("users.username", String.class);

        assertFalse(usernames.isEmpty(), "nenhum usuário retornado");
        assertEquals(usernames.size(), usernames.stream().distinct().count(), "existem usernames duplicados");
    }
}
