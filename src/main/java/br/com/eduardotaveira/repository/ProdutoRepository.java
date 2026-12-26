package br.com.eduardotaveira.repository;

import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.com.eduardotaveira.model.Produto;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

@ApplicationScoped
public class ProdutoRepository {

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    public void salvar(Produto produto) {

        Map<String, AttributeValue> item = Map.of(
                "id", AttributeValue.builder()
                        .s(produto.getId()).build(),

                "name", AttributeValue.builder()
                        .s(produto.getNome()).build(),

                "description", AttributeValue.builder()
                        .s(produto.getDescricao()).build(),

                "price", AttributeValue.builder()
                        .n(produto.getPreco().toPlainString()).build(),

                "amount", AttributeValue.builder()
                        .n(Integer.toString(produto.getQuantidade())).build()
        );

        client.putItem(request -> request
                .tableName(tableName)
                .item(item)
                .conditionExpression("attribute_not_exists(#id)")
                .expressionAttributeNames(Map.of("#id", "id")));
    }
}