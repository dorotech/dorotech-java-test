package br.com.eduardotaveira.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ProdutoExclusaoTest {

    @Inject
    DynamoDbClient dynamoDbClient;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    private final List<String> produtosCriados = new ArrayList<>();

    @BeforeEach
    void verificarAmbienteDeTeste() {

        assertEquals("products-test", tableName);
    }

    @Test
    void deveExcluirProdutoComSucesso() {

        String produtoId = cadastrarProduto("Headset HyperX");

        given()
            .when()
                .delete("/products/{id}", produtoId)
            .then()
                .statusCode(204)
                .body(equalTo(""));

        given()
            .when()
                .get("/products/{id}", produtoId)
            .then()
                .statusCode(404);

        assertTrue(
            dynamoDbClient.getItem(request -> request
                .tableName(tableName)
                .key(Map.of(
                    "id", AttributeValue.builder()
                        .s(produtoId)
                        .build()
                ))
                .consistentRead(true)
            ).item().isEmpty()
        );
    }

    @Test
    void deveRetornar404AoExcluirProdutoInexistente() {

        String produtoId = UUID.randomUUID().toString();

        given()
            .when()
                .delete("/products/{id}", produtoId)
            .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("erro", equalTo("Produto nao encontrado"))
                .body("mensagem", equalTo(
                    "Produto nao encontrado com o ID: " + produtoId
                ));
    }

    @Test
    void deveRetornar404AoExcluirProdutoJaExcluido() {

        String produtoId = cadastrarProduto("Mouse Gamer");

        given()
            .when()
                .delete("/products/{id}", produtoId)
            .then()
                .statusCode(204);

        given()
            .when()
                .delete("/products/{id}", produtoId)
            .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("erro", equalTo("Produto nao encontrado"));
    }

    @Test
    void devePreservarOutrosProdutosAoExcluir() {

        String primeiroProdutoId = cadastrarProduto(
            "Teclado Mecanico"
        );

        String segundoProdutoId = cadastrarProduto(
            "Monitor Gamer"
        );

        given()
            .when()
                .delete("/products/{id}", primeiroProdutoId)
            .then()
                .statusCode(204);

        given()
            .when()
                .get("/products/{id}", primeiroProdutoId)
            .then()
                .statusCode(404);

        given()
            .when()
                .get("/products/{id}", segundoProdutoId)
            .then()
                .statusCode(200)
                .body("id", equalTo(segundoProdutoId))
                .body("name", equalTo("Monitor Gamer"));
    }

    private String cadastrarProduto(String nome) {

        Map<String, Object> produto = Map.of(
            "nome", nome,
            "descricao", "Produto temporario para teste de exclusao",
            "preco", new BigDecimal("249.90"),
            "quantidade", 5
        );

        String produtoId = given()
            .contentType(ContentType.JSON)
            .body(produto)
            .when()
                .post("/products")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        produtosCriados.add(produtoId);

        return produtoId;
    }

    @AfterEach
    void limparDadosDeTeste() {

        assertEquals("products-test", tableName);

        for (String produtoId : produtosCriados) {

            dynamoDbClient.deleteItem(request -> request
                .tableName(tableName)
                .key(Map.of(
                    "id", AttributeValue.builder()
                        .s(produtoId)
                        .build()
                ))
            );
        }

        produtosCriados.clear();
    }
}