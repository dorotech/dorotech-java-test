package br.com.eduardotaveira.resource;

import java.math.BigDecimal;
import java.util.HashMap;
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
public class ProdutoAtualizacaoTest {

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    private String produtoId;

    // Preparar um produto antes de cada teste
    @BeforeEach
    void prepararProduto() {

        assertEquals("products-test", tableName);

        produtoId = given()
                .contentType("application/json")
                .body(Map.of(
                        "nome", "Mouse Logitech",
                        "descricao", "Mouse sem fio",
                        "preco", new BigDecimal("89.90"),
                        "quantidade", 15
                ))
            .when()
                .post("/products")
            .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    // Teste 01 - Atualizar produto existente
    @Test
    void deveAtualizarProdutoComSucesso() {

        given()
            .contentType("application/json")
            .body(dadosAtualizados())
        .when()
            .put("/products/{id}", produtoId)
        .then()
            .statusCode(200)
            .body("id", equalTo(produtoId))
            .body("name", equalTo("Mouse Logitech G305"))
            .body("description", equalTo("Mouse gamer sem fio"))
            .body("price", equalTo(199.9f))
            .body("amount", equalTo(25));

        // Confirmar a persistencia dos novos dados
        given()
        .when()
            .get("/products/{id}", produtoId)
        .then()
            .statusCode(200)
            .body("id", equalTo(produtoId))
            .body("name", equalTo("Mouse Logitech G305"))
            .body("description", equalTo("Mouse gamer sem fio"))
            .body("price", equalTo(199.9f))
            .body("amount", equalTo(25));
    }

    // Teste 02 - Atualizar produto inexistente
    @Test
    void deveRetornar404ParaProdutoInexistente() {

        String idInexistente = UUID.randomUUID().toString();

        given()
            .contentType("application/json")
            .body(dadosAtualizados())
        .when()
            .put("/products/{id}", idInexistente)
        .then()
            .statusCode(404)
            .body("status", equalTo(404))
            .body("erro", equalTo("Produto nao encontrado"));

        // Garantir que o produto nao foi criado
        given()
        .when()
            .get("/products/{id}", idInexistente)
        .then()
            .statusCode(404);
    }

    // Teste 03 - Preco negativo
    @Test
    void deveRejeitarPrecoNegativo() {

        Map<String, Object> dados = dadosAtualizados();

        dados.put("preco", new BigDecimal("-100.00"));

        verificarAtualizacaoInvalida(
                dados,
                "O preco deve ser maior que zero"
        );
    }

    // Teste 04 - Preco igual a zero
    @Test
    void deveRejeitarPrecoZero() {

        Map<String, Object> dados = dadosAtualizados();

        dados.put("preco", BigDecimal.ZERO);

        verificarAtualizacaoInvalida(
                dados,
                "O preco deve ser maior que zero"
        );
    }

    // Teste 05 - Quantidade negativa
    @Test
    void deveRejeitarQuantidadeNegativa() {

        Map<String, Object> dados = dadosAtualizados();

        dados.put("quantidade", -5);

        verificarAtualizacaoInvalida(
                dados,
                "A quantidade nao pode ser negativa"
        );
    }

    // Teste 06 - Quantidade igual a zero
    @Test
    void devePermitirQuantidadeZero() {

        Map<String, Object> dados = dadosAtualizados();

        dados.put("quantidade", 0);

        given()
            .contentType("application/json")
            .body(dados)
        .when()
            .put("/products/{id}", produtoId)
        .then()
            .statusCode(200)
            .body("id", equalTo(produtoId))
            .body("amount", equalTo(0));

        given()
        .when()
            .get("/products/{id}", produtoId)
        .then()
            .statusCode(200)
            .body("amount", equalTo(0));
    }

    // Teste 07 - Nome vazio
    @Test
    void deveRejeitarNomeVazio() {

        Map<String, Object> dados = dadosAtualizados();

        dados.put("nome", "");

        verificarAtualizacaoInvalida(
                dados,
                "O nome do produto e obrigatorio"
        );
    }

    // Teste 08 - Descricao vazia
    @Test
    void deveRejeitarDescricaoVazia() {

        Map<String, Object> dados = dadosAtualizados();

        dados.put("descricao", "");

        verificarAtualizacaoInvalida(
                dados,
                "A descricao do produto e obrigatoria"
        );
    }

    // Teste 09 - Quantidade ausente
    @Test
    void deveRejeitarQuantidadeAusente() {

        Map<String, Object> dados = dadosAtualizados();

        dados.remove("quantidade");

        verificarAtualizacaoInvalida(
                dados,
                "A quantidade do produto e obrigatoria"
        );
    }

    // Gerar dados validos para atualizacao
    private Map<String, Object> dadosAtualizados() {

        Map<String, Object> dados = new HashMap<>();

        dados.put("nome", "Mouse Logitech G305");
        dados.put("descricao", "Mouse gamer sem fio");
        dados.put("preco", new BigDecimal("199.90"));
        dados.put("quantidade", 25);

        return dados;
    }

    // Validar uma atualizacao invalida
    private void verificarAtualizacaoInvalida(
            Map<String, Object> dados, String mensagem) {

        given()
            .contentType("application/json")
            .body(dados)
        .when()
            .put("/products/{id}", produtoId)
        .then()
            .statusCode(400)
            .body("violations.message", hasItem(mensagem));

        // Garantir que os dados originais permanecem intactos
        given()
        .when()
            .get("/products/{id}", produtoId)
        .then()
            .statusCode(200)
            .body("id", equalTo(produtoId))
            .body("name", equalTo("Mouse Logitech"))
            .body("description", equalTo("Mouse sem fio"))
            .body("price", equalTo(89.9f))
            .body("amount", equalTo(15));
    }

    // Remover os dados apos cada teste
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