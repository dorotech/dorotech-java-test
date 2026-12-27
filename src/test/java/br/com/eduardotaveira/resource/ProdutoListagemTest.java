package br.com.eduardotaveira.resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;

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
@TestProfile(ProdutoListagemTest.PerfilListagem.class)
public class ProdutoListagemTest {

    private static final String TABELA_TESTE = "products-list-test";

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    private final List<String> produtosCriados = new ArrayList<>();

    // Configuracao exclusiva para os testes de listagem
    public static class PerfilListagem
            implements QuarkusTestProfile {

        @Override
        public Map<String, String> getConfigOverrides() {

            return Map.of(
                    "app.dynamodb.table-name", TABELA_TESTE
            );
        }
    }

    // Garantir que estamos utilizando a tabela correta
    @BeforeEach
    void verificarAmbienteDeTeste() {

        assertEquals(TABELA_TESTE, tableName);
    }

    // Testar listagem de produtos cadastrados
    @Test
    void deveListarProdutosCadastrados() {

        String primeiroId = cadastrarProduto(
                "Mouse Logitech", "Mouse sem fio", 89.90, 15
        );

        String segundoId = cadastrarProduto(
                "Teclado Logitech", "Teclado sem fio", 149.90, 0
        );

        given()
            .when()
                .get("/products")
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", equalTo(2))
                .body("id", containsInAnyOrder(
                        primeiroId, segundoId
                ))
                .body("name", containsInAnyOrder(
                        "Mouse Logitech", "Teclado Logitech"
                ))
                .body("amount", containsInAnyOrder(15, 0));
    }

    // Testar listagem de tabela vazia
    @Test
    void deveRetornarListaVazia() {

        given()
            .when()
                .get("/products")
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", equalTo(0));
    }

    // Cadastrar produtos para os testes
    private String cadastrarProduto(
            String nome,
            String descricao,
            double preco,
            int quantidade) {

        String id = given()
                .contentType("application/json")
                .body(Map.of(
                        "nome", nome,
                        "descricao", descricao,
                        "preco", preco,
                        "quantidade", quantidade
                ))
            .when()
                .post("/products")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        produtosCriados.add(id);

        return id;
    }

    // Remover somente os produtos criados durante os testes
    @AfterEach
    void limparDadosDeTeste() {

        assertEquals(TABELA_TESTE, tableName);

        for (String id : produtosCriados) {

            client.deleteItem(request -> request
                    .tableName(TABELA_TESTE)
                    .key(Map.of(
                            "id", AttributeValue.builder()
                                    .s(id)
                                    .build()
                    ))
            );
        }

        produtosCriados.clear();
    }
}