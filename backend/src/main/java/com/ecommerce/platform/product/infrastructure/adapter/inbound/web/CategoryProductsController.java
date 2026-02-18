package com.ecommerce.platform.product.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.ListProductsByCategoryUseCase;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.ProductResponse;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/categories/{slug}/products")
public class CategoryProductsController {

    private final ListProductsByCategoryUseCase listProductsByCategoryUseCase;

    public CategoryProductsController(ListProductsByCategoryUseCase listProductsByCategoryUseCase) {
        this.listProductsByCategoryUseCase = listProductsByCategoryUseCase;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<ProductResponse>>> listByCategory(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageResult<Product> result = listProductsByCategoryUseCase.listByCategory(slug, page, size);
        PageResult<ProductResponse> response = mapToResponsePage(result);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    private PageResult<ProductResponse> mapToResponsePage(PageResult<Product> result) {
        var responseContent = result.content().stream()
                .map(ProductResponse::from)
                .toList();

        return PageResult.of(responseContent, result.page(), result.size(),
                result.totalElements(), result.totalPages(), result.last());
    }
}
