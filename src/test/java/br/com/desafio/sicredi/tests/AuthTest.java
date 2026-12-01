package br.com.desafio.sicredi.tests;

import br.com.desafio.sicredi.client.AuthClient;
import br.com.desafio.sicredi.client.UsersClient;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;

/**
 * Fluxo de autenticação documentado: GET /users -> POST /auth/login -> GET /auth/products,
 * com os cenários de erro e os bugs conhecidos (testes BUG-xx, desativados até a correção).
 */
@DisplayName("Autenticação - /auth/login e /auth/products")
class AuthTest {

    private static final String INVALID_PASSWORD = "senha-errada";
    private static final String INVALID_TOKEN = "token-invalido";
    /** Três partes separadas por ponto, como um JWT, mas sem conteúdo válido. */
    private static final String MALFORMED_JWT = "abc.def.ghi";
    /** Mensagem da API (e da documentação) para token inválido ou expirado. */
    private static final String INVALID_OR_EXPIRED = "Invalid/Expired Token!";
    /** Tamanho padrão da página de produtos, como no exemplo da documentação. */
    private static final int DEFAULT_PAGE_SIZE = 30;

    private final AuthClient auth = new AuthClient();

    /** Credenciais de um usuário real de GET /users: nenhuma senha fica no código. */
    private static String username;
    private static String password;

    @BeforeAll
    static void loadUser() {
        JsonPath users = new UsersClient().list()
                .then().statusCode(200)
                .extract().jsonPath();
        username = users.getString("users[0].username");
        password = users.getString("users[0].password");
    }

    @Test
    @DisplayName("CT-04 - Login com credenciais válidas retorna tokens e dados do usuário")
    void shouldLoginWithValidCredentials() {
        auth.login(username, password)
                .then()
                .statusCode(200) // a documentação diz 201: ver BUG-01
                .body("username", equalTo(username))
                .body("accessToken", not(emptyOrNullString())) // a documentação diz "token": ver BUG-02
                .body("refreshToken", not(emptyOrNullString()))
                .body("$", not(hasKey("password"))); // a senha nunca deve voltar na resposta
    }

    @Test
    @DisplayName("CT-05 - Login com senha errada é recusado (400) e não devolve token")
    void shouldRejectInvalidPassword() {
        auth.login(username, INVALID_PASSWORD)
                .then()
                .statusCode(400)
                .body("message", equalTo("Invalid credentials"))
                .body("$", not(hasKey("accessToken")));
    }

    @Test
    @DisplayName("CT-06 - Token válido dá acesso à lista de produtos em /auth/products")
    void shouldListProductsWithValidToken() {
        // Arrange: autentica e guarda o token só para este teste
        String token = auth.accessToken(username, password);

        // Act + Assert: primeira página, no formato do exemplo da documentação
        auth.products(token)
                .then()
                .statusCode(200)
                .body("products", hasSize(DEFAULT_PAGE_SIZE))
                .body("skip", equalTo(0))
                .body("limit", equalTo(DEFAULT_PAGE_SIZE));
    }

    @Test
    @DisplayName("CT-07 - Sem token o acesso é negado (401) e nenhum produto é retornado")
    void shouldDenyAccessWithoutToken() {
        auth.productsWithoutToken()
                .then()
                .statusCode(401) // a documentação diz 403: ver BUG-03
                .body("message", equalTo("Access Token is required"))
                .body("$", not(hasKey("products")));
    }

    @Test
    @DisplayName("CT-08 - Token inválido é recusado (401) e nenhum produto é retornado")
    void shouldDenyAccessWithInvalidToken() {
        auth.products(INVALID_TOKEN)
                .then()
                .statusCode(401)
                .body("message", equalTo(INVALID_OR_EXPIRED))
                .body("$", not(hasKey("products")));
    }

    // Bugs conhecidos: cada teste valida o comportamento esperado (o documentado, ou o correto quando
    // a documentação não diz) e fica desativado até a correção. Detalhes na seção "Bugs" do README.

    @Test
    @Disabled("BUG-01: o login responde 200, a documentação diz 201")
    @DisplayName("BUG-01 - Login válido responde 201, como na documentação")
    void shouldRespondCreatedOnLogin() {
        auth.login(username, password)
                .then()
                .statusCode(201);
    }

    @Test
    @Disabled("BUG-02: o JWT vem no campo accessToken, a documentação diz token")
    @DisplayName("BUG-02 - Login válido devolve o JWT no campo token, como na documentação")
    void shouldReturnDocumentedTokenField() {
        auth.login(username, password)
                .then()
                .body("token", not(emptyOrNullString()));
    }

    @Test
    @Disabled("BUG-03: sem token a resposta é 401 'Access Token is required', a documentação diz 403")
    @DisplayName("BUG-03 - Sem token a resposta é 403 'Authentication Problem', como na documentação")
    void shouldRespondForbiddenWithoutToken() {
        auth.productsWithoutToken()
                .then()
                .statusCode(403)
                .body("message", equalTo("Authentication Problem"));
    }

    @Test
    @Disabled("BUG-04: o corpo do 401 não traz o campo name da documentação")
    @DisplayName("BUG-04 - Token inválido devolve o corpo documentado (name 'JsonWebTokenError' + message)")
    void shouldReturnDocumentedUnauthorizedBody() {
        auth.products(INVALID_TOKEN)
                .then()
                .statusCode(401)
                .body("name", equalTo("JsonWebTokenError"))
                .body("message", equalTo(INVALID_OR_EXPIRED));
    }

    @Test
    @Disabled("BUG-05: token com formato de JWT mas conteúdo inválido gera erro 500")
    @DisplayName("BUG-05 - Token com formato de JWT mas conteúdo inválido é recusado com 401, e não 500")
    void shouldRejectMalformedJwtWithUnauthorized() {
        auth.products(MALFORMED_JWT)
                .then()
                .statusCode(401);
    }

    @Test
    @Disabled("BUG-06: o refreshToken é aceito como token de acesso")
    @DisplayName("BUG-06 - refreshToken não serve como token de acesso")
    void shouldNotAcceptRefreshTokenAsAccessToken() {
        // Arrange: o refreshToken só deveria servir para renovar a sessão
        String refreshToken = auth.login(username, password)
                .then().statusCode(200)
                .extract().path("refreshToken");

        // Act + Assert
        auth.products(refreshToken)
                .then()
                .statusCode(401)
                .body("$", not(hasKey("products")));
    }
}
