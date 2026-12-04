package com.example.work.application;

import com.example.work.domain.exception.ImageAlreadyExistsException;
import com.example.work.domain.exception.InvalidImageException;
import com.example.work.domain.exception.InvalidProductException;
import com.example.work.domain.exception.ProductImageNotFoundException;
import com.example.work.domain.exception.ProductNotFoundException;
import com.example.work.domain.model.Product;
import com.example.work.domain.model.ProductStatus;
import com.example.work.domain.port.in.ProductImageUseCase.ProductImage;
import com.example.work.domain.port.in.SaveProductCommand;
import com.example.work.domain.port.out.ImageStoragePort;
import com.example.work.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};
    private static final BigDecimal PRICE = new BigDecimal("15.00");

    @Mock
    private ProductRepositoryPort products;
    @Mock
    private ImageStoragePort images;

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(products, images);
    }

    private static Product productWithoutImage() {
        return new Product(1L, "Mouse", "desc", PRICE, 5, ProductStatus.ACTIVE, null, null, null, null);
    }

    private static Product productWithImage() {
        return new Product(1L, "Mouse", "desc", PRICE, 5, ProductStatus.ACTIVE,
                "old.png", "image/png", null, null);
    }

    // ---------- CRUD ----------

    @Test
    void createSavesActiveProductWhenStatusOmitted() {
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product created = service.create(new SaveProductCommand("Mouse", "desc", PRICE, 5, null));

        assertThat(created.status()).isEqualTo(ProductStatus.ACTIVE);
        verify(products).save(any(Product.class));
    }

    @Test
    void createRejectsInvalidDataWithoutTouchingPersistence() {
        assertThatThrownBy(() -> service.create(new SaveProductCommand("", null, PRICE, 5, null)))
                .isInstanceOf(InvalidProductException.class);
        assertThatThrownBy(() -> service.create(new SaveProductCommand("A", null, BigDecimal.ZERO, 5, null)))
                .isInstanceOf(InvalidProductException.class);
        assertThatThrownBy(() -> service.create(new SaveProductCommand("A", null, PRICE, -1, null)))
                .isInstanceOf(InvalidProductException.class);

        verifyNoInteractions(products, images);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(products.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L)).isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void listDelegatesStatusFilter() {
        when(products.findAll(ProductStatus.INACTIVE)).thenReturn(List.of(productWithoutImage()));

        assertThat(service.list(ProductStatus.INACTIVE)).hasSize(1);
    }

    @Test
    void updateChangesDetailsKeepingImage() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = service.update(1L,
                new SaveProductCommand("Teclado", "nuevo", new BigDecimal("30"), 2, ProductStatus.INACTIVE));

        assertThat(updated.name()).isEqualTo("Teclado");
        assertThat(updated.status()).isEqualTo(ProductStatus.INACTIVE);
        assertThat(updated.imageKey()).isEqualTo("old.png");
    }

    @Test
    void updateThrowsWhenProductMissing() {
        when(products.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(5L, new SaveProductCommand("A", null, PRICE, 1, null)))
                .isInstanceOf(ProductNotFoundException.class);
        verify(products, never()).save(any());
    }

    // ---------- Eliminación ----------

    @Test
    void deleteRemovesProductAndItsImage() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));

        service.delete(1L);

        verify(products).deleteById(1L);
        verify(images).delete("old.png");
    }

    @Test
    void deleteWithoutImageDoesNotTouchStorage() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithoutImage()));

        service.delete(1L);

        verify(products).deleteById(1L);
        verifyNoInteractions(images);
    }

    @Test
    void deleteStillSucceedsWhenImageFileCannotBeRemoved() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));
        doThrow(new RuntimeException("disco")).when(images).delete("old.png");

        service.delete(1L);

        verify(products).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenProductMissing() {
        when(products.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ProductNotFoundException.class);
        verify(products, never()).deleteById(any());
    }

    // ---------- Imagen ----------

    @Test
    void uploadImageStoresFileAndLinksItToProduct() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithoutImage()));
        when(images.store(PNG, "png")).thenReturn("new.png");
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.uploadImage(1L, PNG);

        assertThat(result.imageKey()).isEqualTo("new.png");
        assertThat(result.imageContentType()).isEqualTo("image/png");
    }

    @Test
    void uploadImageFailsWhenProductAlreadyHasOne() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));

        assertThatThrownBy(() -> service.uploadImage(1L, PNG))
                .isInstanceOf(ImageAlreadyExistsException.class);
        verifyNoInteractions(images);
    }

    @Test
    void uploadImageRejectsInvalidFormatWithoutStoringAnything() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithoutImage()));

        assertThatThrownBy(() -> service.uploadImage(1L, "no soy imagen".getBytes()))
                .isInstanceOf(InvalidImageException.class);
        verifyNoInteractions(images);
        verify(products, never()).save(any());
    }

    @Test
    void uploadImageFailsWhenProductMissing() {
        when(products.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.uploadImage(1L, PNG)).isInstanceOf(ProductNotFoundException.class);
        verifyNoInteractions(images);
    }

    @Test
    void uploadImageRemovesNewFileIfDatabaseSaveFails() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithoutImage()));
        when(images.store(PNG, "png")).thenReturn("new.png");
        when(products.save(any(Product.class))).thenThrow(new IllegalStateException("db caída"));

        assertThatThrownBy(() -> service.uploadImage(1L, PNG)).isInstanceOf(IllegalStateException.class);

        verify(images).delete("new.png");
    }

    @Test
    void replaceImageStoresNewFileAndDeletesPreviousOne() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));
        when(images.store(PNG, "png")).thenReturn("new.png");
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.replaceImage(1L, PNG);

        assertThat(result.imageKey()).isEqualTo("new.png");
        verify(images).delete("old.png");
    }

    @Test
    void replaceImageKeepsPreviousFileWhenNewOneIsInvalid() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));

        assertThatThrownBy(() -> service.replaceImage(1L, new byte[0]))
                .isInstanceOf(InvalidImageException.class);

        verify(images, never()).delete(anyString());
        verify(images, never()).store(any(), anyString());
    }

    @Test
    void replaceImageWorksWhenProductHadNoImage() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithoutImage()));
        when(images.store(PNG, "png")).thenReturn("first.png");
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.replaceImage(1L, PNG).imageKey()).isEqualTo("first.png");
        verify(images, never()).delete(anyString());
    }

    @Test
    void getImageReturnsContentAndType() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));
        when(images.load("old.png")).thenReturn(Optional.of(PNG));

        ProductImage image = service.getImage(1L);

        assertThat(image.content()).isEqualTo(PNG);
        assertThat(image.contentType()).isEqualTo("image/png");
    }

    @Test
    void getImageFailsWhenProductHasNoImage() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithoutImage()));

        assertThatThrownBy(() -> service.getImage(1L)).isInstanceOf(ProductImageNotFoundException.class);
        verifyNoInteractions(images);
    }

    @Test
    void getImageFailsWhenFileIsMissingInStorage() {
        when(products.findById(1L)).thenReturn(Optional.of(productWithImage()));
        when(images.load("old.png")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getImage(1L)).isInstanceOf(ProductImageNotFoundException.class);
    }
}
