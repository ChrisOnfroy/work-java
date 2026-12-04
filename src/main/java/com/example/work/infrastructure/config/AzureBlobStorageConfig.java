package com.example.work.infrastructure.config;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cliente de Azure Blob Storage, solo cuando {@code app.storage.type=azure}.
 *
 * <p>Autenticación: si hay cadena de conexión se usa esa; si no, se usa el endpoint de la cuenta con
 * {@code DefaultAzureCredential} (identidad administrada de App Service, o la sesión de {@code az login}
 * en local). Con identidad administrada no se guarda ningún secreto.
 */
@Configuration
@ConditionalOnProperty(name = "app.storage.type", havingValue = "azure")
public class AzureBlobStorageConfig {

    @Bean
    public BlobContainerClient imageContainerClient(
            @Value("${app.storage.azure.container:product-images}") String containerName,
            @Value("${app.storage.azure.connection-string:}") String connectionString,
            @Value("${app.storage.azure.endpoint:}") String endpoint) {

        BlobServiceClientBuilder builder = new BlobServiceClientBuilder();
        if (!connectionString.isBlank()) {
            builder.connectionString(connectionString);
        } else if (!endpoint.isBlank()) {
            builder.endpoint(endpoint).credential(new DefaultAzureCredentialBuilder().build());
        } else {
            throw new IllegalStateException("Con app.storage.type=azure debe definir "
                    + "AZURE_STORAGE_CONNECTION_STRING o AZURE_STORAGE_ENDPOINT");
        }

        BlobContainerClient container = builder.buildClient().getBlobContainerClient(containerName);
        container.createIfNotExists();
        return container;
    }
}
