package com.ecommerce.platform.product.domain.port.inbound;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;

public interface ListProductsByCategoryUseCase {

    PageResult<Product> listByCategory(String categorySlug, int page, int size);
}
