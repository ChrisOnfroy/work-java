package com.example.work.domain.port.out;

import java.util.Optional;

/** Puerto de salida: almacenamiento de archivos de imagen (fuera de la base de datos). */
public interface ImageStoragePort {

    /** Guarda el contenido y devuelve la clave con la que se podrá recuperar o borrar. */
    String store(byte[] content, String extension);

    Optional<byte[]> load(String key);

    /** Borra el archivo; si no existe no hace nada. */
    void delete(String key);
}
