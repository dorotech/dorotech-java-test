package br.com.eduardotaveira.resource;

import java.util.Map;
import java.util.UUID;

import jakarta.inject.Inject;

import io.quarkus.test.junit.QuarkusTest;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class ProdutoBuscaTest {

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    private String produtoId;

    // Garantir que estamos utilizando a tabela de testes
    @BeforeEach
    void verificarAmbienteDeTeste() {

        assertEquals("products-test", tableName);
    }

    // Buscar produto existente
    @Test
    void deveBuscarProdutoPorId() {

        produtoId = given()
                .contentType("application/json")
                .body(Map.of(
                        "nome", "Mouse Logitech",
                        "descricao", "Mouse sem fio",
                        "preco", 89.90,
                        "quantidade", 15
                ))
            .when()
                .post("/products")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
            .when()
                .get("/products/{id}", produtoId)
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("id", equalTo(produtoId))
                .body("name", equalTo("Mouse Logitech"))
                .body("description", equalTo("Mouse sem fio"))
                .body("price", equalTo(89.9f))
                .body("amount", equalTo(15));
    }

    // Buscar produto inexistente
    @Test
    void deveRetornar404QuandoProdutoNaoExistir() {

        String idInexistente = UUID.randomUUID().toString();

        given()
            .when()
                .get("/products/{id}", idInexistente)
            .then()
                .statusCode(404)
                .contentType("application/json")
                .body("status", equalTo(404))
                .body("erro", equalTo("Produto nao encontrado"))
                .body("mensagem", equalTo(
                        "Produto nao encontrado com o ID: "
                                + idInexistente
                ));
    }

    // Limpar o produto criado durante o teste
    @AfterEach
    void limparDadosDeTeste() {

        assertEquals("products-test", tableName);

        if (produtoId != null) {

            client.deleteItem(request -> request
                    .tableName(tableName)
                    .key(Map.of(
                            "id", AttributeValue.builder()
                                    .s(produtoId)
                                    .build()
                    ))
            );

            produtoId = null;
        }
    }
}