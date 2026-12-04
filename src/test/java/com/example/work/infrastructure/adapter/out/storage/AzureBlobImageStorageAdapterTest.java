package com.example.work.infrastructure.adapter.out.storage;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobStorageException;
import com.example.work.domain.exception.ImageStorageException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AzureBlobImageStorageAdapterTest {

    @Mock
    private BlobContainerClient container;
    @Mock
    private BlobClient blob;

    private AzureBlobImageStorageAdapter storage;

    @BeforeEach
    void setUp() {
        storage = new AzureBlobImageStorageAdapter(container);
    }

    @Test
    void storeUploadsWithGeneratedKeyWithoutOverwriting() {
        when(container.getBlobClient(anyString())).thenReturn(blob);

        String key = storage.store(new byte[]{1, 2, 3}, "png");

        assertThat(key).endsWith(".png");
        verify(container).getBlobClient(key);
        verify(blob).upload(any(BinaryData.class), eq(false));
    }

    @Test
    void storeWrapsAzureFailures() {
        when(container.getBlobClient(anyString())).thenReturn(blob);
        when(blob.upload(any(BinaryData.class), eq(false))).thenThrow(new IllegalStateException("azure caído"));

        assertThatThrownBy(() -> storage.store(new byte[]{1}, "jpg"))
                .isInstanceOf(ImageStorageException.class);
    }

    @Test
    void loadReturnsBlobContent() {
        byte[] content = {9, 8, 7};
        when(container.getBlobClient("a.png")).thenReturn(blob);
        when(blob.downloadContent()).thenReturn(BinaryData.fromBytes(content));

        assertThat(storage.load("a.png").orElseThrow()).isEqualTo(content);
    }

    @Test
    void loadReturnsEmptyWhenBlobDoesNotExist() {
        BlobStorageException notFound = mock(BlobStorageException.class);
        when(notFound.getStatusCode()).thenReturn(404);
        when(container.getBlobClient("x.png")).thenReturn(blob);
        when(blob.downloadContent()).thenThrow(notFound);

        assertThat(storage.load("x.png")).isEmpty();
    }

    @Test
    void loadWrapsOtherAzureErrors() {
        BlobStorageException forbidden = mock(BlobStorageException.class);
        when(forbidden.getStatusCode()).thenReturn(403);
        when(container.getBlobClient("x.png")).thenReturn(blob);
        when(blob.downloadContent()).thenThrow(forbidden);

        assertThatThrownBy(() -> storage.load("x.png")).isInstanceOf(ImageStorageException.class);
    }

    @Test
    void deleteRemovesTheBlobIfItExists() {
        when(container.getBlobClient("a.png")).thenReturn(blob);

        storage.delete("a.png");

        verify(blob).deleteIfExists();
    }

    @Test
    void deleteWrapsAzureFailures() {
        when(container.getBlobClient("a.png")).thenReturn(blob);
        when(blob.deleteIfExists()).thenThrow(new IllegalStateException("azure caído"));

        assertThatThrownBy(() -> storage.delete("a.png")).isInstanceOf(ImageStorageException.class);
    }
}
