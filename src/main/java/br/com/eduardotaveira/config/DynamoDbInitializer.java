package br.com.eduardotaveira.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import io.quarkus.runtime.StartupEvent;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.waiters.DynamoDbWaiter;

@ApplicationScoped
public class DynamoDbInitializer {

    private static final Logger LOG =
            Logger.getLogger(DynamoDbInitializer.class);

    @Inject
    DynamoDbClient client;

    @ConfigProperty(name = "app.dynamodb.table-name")
    String tableName;

    public void inicializar(@Observes StartupEvent event) {

        LOG.infof("Verificando tabela: %s", tableName);

        try {

            client.describeTable(request ->
                    request.tableName(tableName));

            LOG.infof("A tabela %s ja existe.", tableName);

        } catch (ResourceNotFoundException e) {

            criarTabela();
        }

        try (DynamoDbWaiter waiter = client.waiter()) {

            waiter.waitUntilTableExists(request ->
                    request.tableName(tableName))
                    .matched()
                    .response()
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Tabela indisponivel: " + tableName));
        }

        LOG.infof("Tabela %s disponivel para uso.", tableName);
    }

    private void criarTabela() {

        CreateTableRequest request = CreateTableRequest.builder()
                .tableName(tableName)
                .attributeDefinitions(
                        AttributeDefinition.builder()
                                .attributeName("id")
                                .attributeType(ScalarAttributeType.S)
                                .build()
                )
                .keySchema(
                        KeySchemaElement.builder()
                                .attributeName("id")
                                .keyType(KeyType.HASH)
                                .build()
                )
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .build();

        try {

            client.createTable(request);

            LOG.infof("Tabela %s criada com sucesso.", tableName);

        } catch (ResourceInUseException e) {

            LOG.infof("A tabela %s ja esta sendo criada ou existe.",
                    tableName);
        }
    }
}