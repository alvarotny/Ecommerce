package com.ecommerce.platform.category.application;

import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.inbound.ListCategoriesUseCase;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ListCategoriesService implements ListCategoriesUseCase {

    private final CategoryRepository categoryRepository;

    public ListCategoriesService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> listActive() {
        return categoryRepository.findAllActive();
    }
}
