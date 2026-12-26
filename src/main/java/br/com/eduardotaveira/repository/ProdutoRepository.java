package br.com.eduardotaveira.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    // Cadastrar produto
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
                        .n(String.valueOf(produto.getQuantidade())).build()
        );

        client.putItem(request -> request
                .tableName(tableName)
                .item(item)
                .conditionExpression("attribute_not_exists(#id)")
                .expressionAttributeNames(Map.of("#id", "id"))
        );
    }

    // Listar todos os produtos
    public List<Produto> listarTodos() {

        List<Produto> produtos = new ArrayList<>();

        var resultado = client.scanPaginator(request -> request
                .tableName(tableName)
        );

        for (Map<String, AttributeValue> item : resultado.items()) {

            produtos.add(converterParaProduto(item));
        }

        return produtos;
    }

    // Buscar produto por ID
    public Optional<Produto> buscarPorId(String id) {

        var resultado = client.getItem(request -> request
                .tableName(tableName)
                .key(Map.of(
                        "id", AttributeValue.builder()
                                .s(id)
                                .build()
                ))
                .consistentRead(true)
        );

        if (resultado.item().isEmpty()) {

            return Optional.empty();
        }

        return Optional.of(
                converterParaProduto(resultado.item())
        );
    }

    // Converter registro do DynamoDB para objeto Java
    private Produto converterParaProduto(
            Map<String, AttributeValue> item) {

        return new Produto(
                item.get("id").s(),
                item.get("name").s(),
                item.get("description").s(),
                new BigDecimal(item.get("price").n()),
                Integer.parseInt(item.get("amount").n())
        );
    }
}