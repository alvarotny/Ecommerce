package com.ecommerce.platform.category.domain.port.inbound;

import java.util.UUID;

public interface DeleteCategoryUseCase {

    void delete(UUID id);
}
