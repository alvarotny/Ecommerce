package com.ecommerce.platform.product.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.GetProductUseCase;
import com.ecommerce.platform.product.domain.port.inbound.ListProductsByCategoryUseCase;
import com.ecommerce.platform.product.domain.port.inbound.SearchProductsUseCase;
import com.ecommerce.platform.product.domain.port.inbound.SearchProductsUseCase.SearchCriteria;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.ProductResponse;
import com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto.ProductSearchRequest;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/v1/products")
public class ProductController {

    private final GetProductUseCase getProductUseCase;
    private final SearchProductsUseCase searchProductsUseCase;
    private final ListProductsByCategoryUseCase listProductsByCategoryUseCase;

    public ProductController(GetProductUseCase getProductUseCase,
                             SearchProductsUseCase searchProductsUseCase,
                             ListProductsByCategoryUseCase listProductsByCategoryUseCase) {
        this.getProductUseCase = getProductUseCase;
        this.searchProductsUseCase = searchProductsUseCase;
        this.listProductsByCategoryUseCase = listProductsByCategoryUseCase;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<ProductResponse>>> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {

        ProductSearchRequest request = new ProductSearchRequest(
                query, categoryId, minPrice, maxPrice, page, size, sortBy, sortDirection);

        PageResult<Product> result = searchProductsUseCase.search(request.toSearchCriteria());
        PageResult<ProductResponse> response = mapToResponsePage(result);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProductResponse>> getBySlug(@PathVariable String slug) {
        Product product = getProductUseCase.getBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<ProductResponse>>> search(
            @RequestParam("q") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        SearchCriteria criteria = new SearchCriteria(
                query, null, null, null, page, size, "createdAt", "desc");

        PageResult<Product> result = searchProductsUseCase.search(criteria);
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
