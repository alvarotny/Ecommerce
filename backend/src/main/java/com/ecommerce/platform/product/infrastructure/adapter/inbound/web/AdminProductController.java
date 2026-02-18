package com.ecommerce.platform.product.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.CreateProductUseCase;
import com.ecommerce.platform.product.domain.port.inbound.DeleteProductUseCase;
import com.ecommerce.platform.product.domain.port.inbound.UpdateProductUseCase;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.CreateProductRequest;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.ProductResponse;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.UpdateProductRequest;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/admin/products")
public class AdminProductController {

    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;

    public AdminProductController(CreateProductUseCase createProductUseCase,
                                  UpdateProductUseCase updateProductUseCase,
                                  DeleteProductUseCase deleteProductUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @Valid @RequestBody CreateProductRequest request) {
        Product product = createProductUseCase.create(
                request.categoryId(), request.name(), request.description(),
                request.price(), request.stockQuantity(), request.imageUrl());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(ProductResponse.from(product)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request) {
        Product product = updateProductUseCase.update(
                id, request.categoryId(), request.name(), request.description(),
                request.price(), request.stockQuantity(), request.imageUrl());

        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        deleteProductUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}
