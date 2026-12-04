package com.example.work.infrastructure.adapter.out.storage;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobStorageException;
import com.example.work.domain.exception.ImageStorageException;
import com.example.work.domain.port.out.ImageStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de salida: guarda las imágenes en Azure Blob Storage. Se activa con
 * {@code app.storage.type=azure}. El contenedor es privado: las imágenes se sirven a través de la API.
 */
@Component
@ConditionalOnProperty(name = "app.storage.type", havingValue = "azure")
@RequiredArgsConstructor
public class AzureBlobImageStorageAdapter implements ImageStoragePort {

    private static final int NOT_FOUND = 404;

    private final BlobContainerClient container;

    @Override
    public String store(byte[] content, String extension) {
        // El nombre lo genera el sistema (UUID); overwrite=false evita pisar un blob existente.
        String key = UUID.randomUUID() + "." + extension;
        try {
            container.getBlobClient(key).upload(BinaryData.fromBytes(content), false);
        } catch (RuntimeException e) {
            throw new ImageStorageException("No se pudo guardar la imagen en Azure Blob Storage", e);
        }
        return key;
    }

    @Override
    public Optional<byte[]> load(String key) {
        BlobClient blob = container.getBlobClient(key);
        try {
            return Optional.of(blob.downloadContent().toBytes());
        } catch (BlobStorageException e) {
            if (e.getStatusCode() == NOT_FOUND) {
                return Optional.empty();
            }
            throw new ImageStorageException("No se pudo leer la imagen de Azure Blob Storage", e);
        } catch (RuntimeException e) {
            throw new ImageStorageException("No se pudo leer la imagen de Azure Blob Storage", e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            container.getBlobClient(key).deleteIfExists();
        } catch (RuntimeException e) {
            throw new ImageStorageException("No se pudo borrar la imagen de Azure Blob Storage", e);
        }
    }
}
