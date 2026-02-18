package com.ecommerce.platform.category.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.category.domain.exception.CategoryNotFoundException;
import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.inbound.GetCategoryTreeUseCase;
import com.ecommerce.platform.category.domain.port.inbound.GetCategoryTreeUseCase.CategoryTreeNode;
import com.ecommerce.platform.category.domain.port.inbound.ListCategoriesUseCase;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto.CategoryResponse;
import com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto.CategoryTreeResponse;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/categories")
public class CategoryController {

    private final ListCategoriesUseCase listCategoriesUseCase;
    private final GetCategoryTreeUseCase getCategoryTreeUseCase;
    private final CategoryRepository categoryRepository;

    public CategoryController(ListCategoriesUseCase listCategoriesUseCase,
                              GetCategoryTreeUseCase getCategoryTreeUseCase,
                              CategoryRepository categoryRepository) {
        this.listCategoriesUseCase = listCategoriesUseCase;
        this.getCategoryTreeUseCase = getCategoryTreeUseCase;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listActive() {
        List<CategoryResponse> categories = listCategoriesUseCase.listActive().stream()
                .map(CategoryResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<List<CategoryTreeResponse>>> getCategoryTree() {
        List<CategoryTreeResponse> tree = getCategoryTreeUseCase.getTree().stream()
                .map(CategoryTreeResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.success(tree));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<CategoryResponse>> findBySlug(@PathVariable String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new CategoryNotFoundException(slug));

        return ResponseEntity.ok(ApiResponse.success(CategoryResponse.from(category)));
    }
}
