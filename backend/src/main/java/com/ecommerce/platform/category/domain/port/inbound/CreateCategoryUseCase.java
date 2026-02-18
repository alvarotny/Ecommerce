package com.ecommerce.platform.category.domain.port.inbound;

import com.ecommerce.platform.category.domain.model.Category;

import java.util.UUID;

public interface CreateCategoryUseCase {

    Category create(String name, String description, UUID parentId, int displayOrder);
}
