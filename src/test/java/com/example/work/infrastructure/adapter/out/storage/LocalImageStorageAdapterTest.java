package com.example.work.infrastructure.adapter.out.storage;

import com.example.work.domain.exception.ImageStorageException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalImageStorageAdapterTest {

    @TempDir
    Path tempDir;

    private LocalImageStorageAdapter storage;

    @BeforeEach
    void setUp() {
        storage = new LocalImageStorageAdapter(tempDir.toString());
    }

    @Test
    void storesLoadsAndDeletesAFile() throws Exception {
        byte[] content = {1, 2, 3};

        String key = storage.store(content, "png");

        assertThat(key).endsWith(".png");
        assertThat(Files.exists(tempDir.resolve(key))).isTrue();
        assertThat(storage.load(key).orElseThrow()).isEqualTo(content);

        storage.delete(key);

        assertThat(Files.exists(tempDir.resolve(key))).isFalse();
        assertThat(storage.load(key)).isEmpty();
    }

    @Test
    void deletingAMissingFileDoesNothing() {
        storage.delete("no-existe.png");
    }

    @Test
    void rejectsKeysThatEscapeTheStorageFolder() {
        assertThatThrownBy(() -> storage.load("../secreto.txt")).isInstanceOf(ImageStorageException.class);
        assertThatThrownBy(() -> storage.delete("../../etc/passwd")).isInstanceOf(ImageStorageException.class);
    }

    @Test
    void generatesDifferentKeysForEachFile() {
        assertThat(storage.store(new byte[]{1}, "jpg")).isNotEqualTo(storage.store(new byte[]{1}, "jpg"));
    }
}
