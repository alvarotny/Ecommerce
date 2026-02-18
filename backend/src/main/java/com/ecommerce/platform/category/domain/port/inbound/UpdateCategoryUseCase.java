package com.ecommerce.platform.category.domain.port.inbound;

import com.ecommerce.platform.category.domain.model.Category;

import java.util.UUID;

public interface UpdateCategoryUseCase {

    Category update(UUID id, String name, String description, UUID parentId, int displayOrder);
}
