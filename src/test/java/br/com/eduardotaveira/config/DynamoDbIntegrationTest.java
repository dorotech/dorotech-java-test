package br.com.eduardotaveira.config;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.TableStatus;

@QuarkusTest
public class DynamoDbIntegrationTest {

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    @Test
    void deveCriarTabelaCorretamente() {

        DescribeTableResponse response = client.describeTable(
                request -> request.tableName(tableName)
        );

        assertEquals("products-test", response.table().tableName());

        assertEquals(TableStatus.ACTIVE, response.table().tableStatus());

        assertEquals(1, response.table().keySchema().size());

        assertEquals("id",
                response.table().keySchema().get(0).attributeName());

        assertEquals(KeyType.HASH,
                response.table().keySchema().get(0).keyType());

        assertEquals(ScalarAttributeType.S,
                response.table().attributeDefinitions().get(0).attributeType());
    }

    @Test
    void deveSalvarERecuperarProduto() {

        String id = UUID.randomUUID().toString();

        assertEquals("products-test", tableName);

        Map<String, AttributeValue> produto = Map.of(
                "id", AttributeValue.builder().s(id).build(),
                "name", AttributeValue.builder().s("Teclado").build(),
                "description", AttributeValue.builder().s("Teclado mecanico").build(),
                "price", AttributeValue.builder().n("149.90").build(),
                "amount", AttributeValue.builder().n("2").build()
        );

        Map<String, AttributeValue> chave = Map.of(
                "id", AttributeValue.builder().s(id).build()
        );

        try {

            client.putItem(request -> request
                    .tableName(tableName)
                    .item(produto));

            GetItemResponse response = client.getItem(request -> request
                    .tableName(tableName)
                    .key(chave)
                    .consistentRead(true));

            assertFalse(response.item().isEmpty());

            assertEquals(id, response.item().get("id").s());

            assertEquals("Teclado",
                    response.item().get("name").s());

            assertEquals("Teclado mecanico",
                    response.item().get("description").s());

            assertEquals(0, new BigDecimal("149.90").compareTo(
                    new BigDecimal(response.item().get("price").n())));

            assertEquals("2", response.item().get("amount").n());

        } finally {

            client.deleteItem(request -> request
                    .tableName(tableName)
                    .key(chave));
        }

        GetItemResponse responseExclusao = client.getItem(request -> request
                .tableName(tableName)
                .key(chave)
                .consistentRead(true));

        assertTrue(responseExclusao.item().isEmpty());
    }
}