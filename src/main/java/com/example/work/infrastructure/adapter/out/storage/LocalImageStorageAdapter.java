package com.example.work.infrastructure.adapter.out.storage;

import com.example.work.domain.exception.ImageStorageException;
import com.example.work.domain.port.out.ImageStoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de salida: guarda las imágenes como archivos en una carpeta del disco. Cambiarlo por
 * S3, Azure Blob u otro servicio solo requiere otra implementación de {@link ImageStoragePort}.
 */
@Component
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalImageStorageAdapter implements ImageStoragePort {

    private final Path root;

    public LocalImageStorageAdapter(@Value("${app.storage.location:./uploads}") String location) {
        this.root = Path.of(location).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new ImageStorageException("No se pudo crear el directorio de imágenes", e);
        }
    }

    @Override
    public String store(byte[] content, String extension) {
        // El nombre lo genera el sistema (UUID): el cliente nunca decide la ruta del archivo.
        String key = UUID.randomUUID() + "." + extension;
        try {
            Files.write(resolve(key), content, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new ImageStorageException("No se pudo guardar la imagen", e);
        }
        return key;
    }

    @Override
    public Optional<byte[]> load(String key) {
        Path file = resolve(key);
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readAllBytes(file));
        } catch (IOException e) {
            throw new ImageStorageException("No se pudo leer la imagen", e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException e) {
            throw new ImageStorageException("No se pudo borrar la imagen", e);
        }
    }

    /** Resuelve la clave dentro de la carpeta raíz e impide salirse de ella (path traversal). */
    private Path resolve(String key) {
        Path file = root.resolve(key).normalize();
        if (!file.startsWith(root)) {
            throw new ImageStorageException("Ruta de imagen no válida");
        }
        return file;
    }
}
