package com.example.work.infrastructure.adapter.in.web;

import com.example.work.domain.exception.ImageStorageException;
import com.example.work.domain.model.ProductStatus;
import com.example.work.domain.port.in.ProductImageUseCase;
import com.example.work.domain.port.in.ProductImageUseCase.ProductImage;
import com.example.work.domain.port.in.ProductUseCase;
import com.example.work.infrastructure.adapter.in.web.dto.ProductRequest;
import com.example.work.infrastructure.adapter.in.web.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.List;

/** Adaptador de entrada REST: traduce HTTP a llamadas a los puertos de entrada del dominio. */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Productos", description = "CRUD de productos y gestión de su imagen")
public class ProductController {

    private final ProductUseCase productUseCase;
    private final ProductImageUseCase imageUseCase;

    public ProductController(ProductUseCase productUseCase, ProductImageUseCase imageUseCase) {
        this.productUseCase = productUseCase;
        this.imageUseCase = imageUseCase;
    }

    @PostMapping
    @Operation(summary = "Crear un producto")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse created = ProductResponse.from(productUseCase.create(request.toCommand()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Opcionalmente filtrados por estado")
    public List<ProductResponse> list(@RequestParam(required = false) ProductStatus status) {
        return productUseCase.list(status).stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un producto por id")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    public ProductResponse getById(@PathVariable Long id) {
        return ProductResponse.from(productUseCase.getById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(productUseCase.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un producto y su imagen")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cargar la imagen de un producto",
            description = "Formatos JPG, PNG o WebP de hasta 5 MB. Falla si ya tiene imagen.")
    @ApiResponse(responseCode = "201", description = "Imagen cargada")
    @ApiResponse(responseCode = "400", description = "Archivo vacío, formato no permitido o mayor a 5 MB")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    @ApiResponse(responseCode = "409", description = "El producto ya tiene imagen")
    public ResponseEntity<ProductResponse> uploadImage(@PathVariable Long id,
                                                       @RequestPart("file") MultipartFile file) {
        ProductResponse body = ProductResponse.from(imageUseCase.uploadImage(id, readBytes(file)));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Actualizar o reemplazar la imagen de un producto",
            description = "Formatos JPG, PNG o WebP de hasta 5 MB. La imagen anterior se elimina.")
    @ApiResponse(responseCode = "400", description = "Archivo vacío, formato no permitido o mayor a 5 MB")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    public ProductResponse replaceImage(@PathVariable Long id,
                                        @RequestPart("file") MultipartFile file) {
        return ProductResponse.from(imageUseCase.replaceImage(id, readBytes(file)));
    }

    @GetMapping("/{id}/image")
    @Operation(summary = "Consultar la imagen de un producto")
    @ApiResponse(responseCode = "200", description = "Imagen",
            content = @Content(mediaType = "image/*"))
    @ApiResponse(responseCode = "404", description = "El producto no existe o no tiene imagen")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        ProductImage image = imageUseCase.getImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.noCache())
                .header("X-Content-Type-Options", "nosniff")
                .body(image.content());
    }

    private static byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new ImageStorageException("No se pudo leer el archivo recibido", e);
        }
    }
}
