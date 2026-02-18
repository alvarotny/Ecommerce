package com.ecommerce.platform.product.domain.port.inbound;

import com.ecommerce.platform.product.domain.model.Product;

public interface GetProductUseCase {

    Product getBySlug(String slug);
}
