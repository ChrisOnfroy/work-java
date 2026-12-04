package com.example.work.domain.model;

import com.example.work.domain.exception.InvalidProductException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private static final BigDecimal PRICE = new BigDecimal("10.50");

    @Test
    void createsActiveProductByDefault() {
        Product product = Product.create("  Mouse  ", "desc", PRICE, 5, null);

        assertThat(product.name()).isEqualTo("Mouse");
        assertThat(product.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(product.hasImage()).isFalse();
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> Product.create("   ", null, PRICE, 1, null))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("nombre");
        assertThatThrownBy(() -> Product.create(null, null, PRICE, 1, null))
                .isInstanceOf(InvalidProductException.class);
    }

    @Test
    void rejectsPriceZeroNegativeOrNull() {
        assertThatThrownBy(() -> Product.create("A", null, BigDecimal.ZERO, 1, null))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("precio");
        assertThatThrownBy(() -> Product.create("A", null, new BigDecimal("-1"), 1, null))
                .isInstanceOf(InvalidProductException.class);
        assertThatThrownBy(() -> Product.create("A", null, null, 1, null))
                .isInstanceOf(InvalidProductException.class);
    }

    @Test
    void rejectsNegativeStockButAllowsZero() {
        assertThatThrownBy(() -> Product.create("A", null, PRICE, -1, null))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("stock");
        assertThat(Product.create("A", null, PRICE, 0, null).stock()).isZero();
    }

    @Test
    void withDetailsKeepsIdImageAndDates() {
        Product original = new Product(7L, "A", null, PRICE, 1, ProductStatus.ACTIVE,
                "k.png", "image/png", null, null);

        Product updated = original.withDetails("B", "d", new BigDecimal("20"), 3, ProductStatus.INACTIVE);

        assertThat(updated.id()).isEqualTo(7L);
        assertThat(updated.imageKey()).isEqualTo("k.png");
        assertThat(updated.name()).isEqualTo("B");
        assertThat(updated.status()).isEqualTo(ProductStatus.INACTIVE);
    }

    @Test
    void withDetailsKeepsCurrentStatusWhenNoneGiven() {
        Product original = new Product(1L, "A", null, PRICE, 1, ProductStatus.INACTIVE,
                null, null, null, null);

        assertThat(original.withDetails("A", null, PRICE, 1, null).status())
                .isEqualTo(ProductStatus.INACTIVE);
    }

    @Test
    void withImageStoresKeyAndContentType() {
        Product product = Product.create("A", null, PRICE, 1, null).withImage("x.webp", ImageType.WEBP);

        assertThat(product.hasImage()).isTrue();
        assertThat(product.imageContentType()).isEqualTo("image/webp");
    }
}
