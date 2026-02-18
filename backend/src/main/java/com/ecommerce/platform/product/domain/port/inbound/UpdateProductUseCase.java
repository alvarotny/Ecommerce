package com.ecommerce.platform.product.domain.port.inbound;

import com.ecommerce.platform.product.domain.model.Product;

import java.math.BigDecimal;
import java.util.UUID;

public interface UpdateProductUseCase {

    Product update(UUID id, UUID categoryId, String name, String description,
                   BigDecimal price, int stockQuantity, String imageUrl);
}
