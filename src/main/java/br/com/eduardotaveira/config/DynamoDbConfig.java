package br.com.eduardotaveira.config;

import java.net.URI;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Disposes;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@ApplicationScoped
public class DynamoDbConfig {

    @ConfigProperty(name = "app.dynamodb.endpoint")
    String endpoint;

    @ConfigProperty(name = "app.dynamodb.region")
    String region;

    @ConfigProperty(name = "app.dynamodb.access-key")
    String accessKey;

    @ConfigProperty(name = "app.dynamodb.secret-key")
    String secretKey;

    @Produces
    @ApplicationScoped
    public DynamoDbClient dynamoDbClient() {

        return DynamoDbClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(
                    StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                    )
                )
                .build();
    }

    public void fecharCliente(@Disposes DynamoDbClient client) {
        client.close();
    }
}