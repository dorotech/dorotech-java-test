package br.com.eduardotaveira.resource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;

@QuarkusTest
public class ProdutoResourceTest {

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    private String produtoId;

    @BeforeEach
    void prepararTeste() {
        assertEquals("products-test", tableName);
        produtoId = null;
    }

    private Map<String, Object> produtoValido() {

        return new HashMap<>(Map.of(
                "nome", "Monitor Dell",
                "descricao", "Monitor de 27 polegadas",
                "preco", new BigDecimal("1299.90"),
                "quantidade", 10
        ));
    }

    private Response enviarProduto(Map<String, Object> produto) {

        Response response = given()
                .contentType(ContentType.JSON)
                .body(produto)
                .when()
                .post("/products");

        if (response.statusCode() == 201) {
            produtoId = response.jsonPath().getString("id");
        }

        return response;
    }

    @Test
    void deveCadastrarProdutoComSucesso() {

        Response response = enviarProduto(produtoValido());

        assertEquals(201, response.statusCode());

        assertNotNull(produtoId);

        assertDoesNotThrow(() -> UUID.fromString(produtoId));

        assertEquals("Monitor Dell",
                response.jsonPath().getString("name"));

        assertEquals("Monitor de 27 polegadas",
                response.jsonPath().getString("description"));

        assertEquals(10,
                response.jsonPath().getInt("amount"));

        assertEquals(0, new BigDecimal("1299.90").compareTo(
                new BigDecimal(response.jsonPath().getString("price"))));

        String location = response.getHeader("Location");

        assertNotNull(location);

        assertTrue(location.endsWith("/products/" + produtoId));

        GetItemResponse registro = client.getItem(request -> request
                .tableName(tableName)
                .key(Map.of(
                        "id", AttributeValue.builder()
                                .s(produtoId).build()
                ))
                .consistentRead(true));

        assertFalse(registro.item().isEmpty());

        assertEquals("Monitor Dell",
                registro.item().get("name").s());

        assertEquals("Monitor de 27 polegadas",
                registro.item().get("description").s());

        assertEquals("10",
                registro.item().get("amount").n());

        assertEquals(0, new BigDecimal("1299.90").compareTo(
                new BigDecimal(registro.item().get("price").n())));
    }

    @Test
    void deveRejeitarNomeVazio() {

        Map<String, Object> produto = produtoValido();

        produto.put("nome", "");

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("O nome do produto e obrigatorio"));
    }

    @Test
    void deveRejeitarDescricaoVazia() {

        Map<String, Object> produto = produtoValido();

        produto.put("descricao", "");

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("A descricao do produto e obrigatoria"));
    }

    @Test
    void deveRejeitarPrecoNegativo() {

        Map<String, Object> produto = produtoValido();

        produto.put("preco", -100);

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("O preco deve ser maior que zero"));
    }

    @Test
    void deveRejeitarPrecoZero() {

        Map<String, Object> produto = produtoValido();

        produto.put("preco", 0);

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("O preco deve ser maior que zero"));
    }

    @Test
    void deveRejeitarPrecoAusente() {

        Map<String, Object> produto = produtoValido();

        produto.remove("preco");

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("O preco do produto e obrigatorio"));
    }

    @Test
    void deveRejeitarQuantidadeNegativa() {

        Map<String, Object> produto = produtoValido();

        produto.put("quantidade", -5);

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("A quantidade nao pode ser negativa"));
    }

    @Test
    void deveRejeitarQuantidadeAusente() {

        Map<String, Object> produto = produtoValido();

        produto.remove("quantidade");

        enviarProduto(produto)
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("A quantidade do produto e obrigatoria"));
    }

    @Test
    void deveAceitarEstoqueZerado() {

        Map<String, Object> produto = produtoValido();

        produto.put("quantidade", 0);

        Response response = enviarProduto(produto);

        assertEquals(201, response.statusCode());

        assertEquals(0,
                response.jsonPath().getInt("amount"));
    }

    @Test
    void deveAceitarAtributosEmIngles() {

        Map<String, Object> produto = Map.of(
                "name", "Monitor Dell",
                "description", "Monitor de 27 polegadas",
                "price", new BigDecimal("1299.90"),
                "amount", 10
        );

        Response response = enviarProduto(produto);

        assertEquals(201, response.statusCode());

        assertNotNull(produtoId);

        assertEquals("Monitor Dell",
                response.jsonPath().getString("name"));
    }

    @AfterEach
    void limparDadosDeTeste() {

        if (produtoId != null) {

            client.deleteItem(request -> request
                    .tableName(tableName)
                    .key(Map.of(
                            "id", AttributeValue.builder()
                                    .s(produtoId).build()
                    )));
        }
    }
}