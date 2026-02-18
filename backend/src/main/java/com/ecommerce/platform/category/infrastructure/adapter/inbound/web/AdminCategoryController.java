package com.ecommerce.platform.category.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.inbound.CreateCategoryUseCase;
import com.ecommerce.platform.category.domain.port.inbound.DeleteCategoryUseCase;
import com.ecommerce.platform.category.domain.port.inbound.UpdateCategoryUseCase;
import com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto.CategoryResponse;
import com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto.CreateCategoryRequest;
import com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto.UpdateCategoryRequest;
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
@RequestMapping("/v1/admin/categories")
public class AdminCategoryController {

    private final CreateCategoryUseCase createCategoryUseCase;
    private final UpdateCategoryUseCase updateCategoryUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;

    public AdminCategoryController(CreateCategoryUseCase createCategoryUseCase,
                                   UpdateCategoryUseCase updateCategoryUseCase,
                                   DeleteCategoryUseCase deleteCategoryUseCase) {
        this.createCategoryUseCase = createCategoryUseCase;
        this.updateCategoryUseCase = updateCategoryUseCase;
        this.deleteCategoryUseCase = deleteCategoryUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CreateCategoryRequest request) {
        Category category = createCategoryUseCase.create(
                request.name(), request.description(),
                request.parentId(), request.displayOrder());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(CategoryResponse.from(category)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        Category category = updateCategoryUseCase.update(
                id, request.name(), request.description(),
                request.parentId(), request.displayOrder());

        return ResponseEntity.ok(ApiResponse.success(CategoryResponse.from(category)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        deleteCategoryUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}
