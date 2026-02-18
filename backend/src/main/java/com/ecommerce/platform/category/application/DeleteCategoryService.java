package com.ecommerce.platform.category.application;

import com.ecommerce.platform.category.domain.exception.CategoryNotFoundException;
import com.ecommerce.platform.category.domain.port.inbound.DeleteCategoryUseCase;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class DeleteCategoryService implements DeleteCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public DeleteCategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void delete(UUID id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id.toString()));

        categoryRepository.deleteById(id);
    }
}
