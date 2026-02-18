package com.ecommerce.platform.product.domain.port.inbound;

import java.util.UUID;

public interface DeleteProductUseCase {

    void delete(UUID id);
}
