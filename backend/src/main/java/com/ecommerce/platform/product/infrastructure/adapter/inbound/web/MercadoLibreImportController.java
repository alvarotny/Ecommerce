package com.ecommerce.platform.product.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.product.application.MercadoLibreIntegrationService;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.MercadoLibreImportRequest;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.ProductResponse;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin-only endpoint for importing products from MercadoLibre.
 * Secured by SecurityConfig: /v1/admin/** requires ROLE_ADMIN.
 */
@RestController
@RequestMapping("/v1/admin/products/import")
public class MercadoLibreImportController {

    private final MercadoLibreIntegrationService integrationService;

    public MercadoLibreImportController(MercadoLibreIntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @PostMapping("/mercadolibre")
    public ResponseEntity<ApiResponse<ProductResponse>> importFromMercadoLibre(
            @Valid @RequestBody MercadoLibreImportRequest request) {
        Product product = integrationService.importProduct(request.mlId(), request.categoryId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(ProductResponse.from(product)));
    }
}
