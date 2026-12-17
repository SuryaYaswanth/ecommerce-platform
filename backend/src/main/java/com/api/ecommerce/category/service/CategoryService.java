package com.api.ecommerce.category.service;

import com.api.ecommerce.category.dto.CategoryRequest;
import com.api.ecommerce.category.dto.CategoryResponse;
import com.api.ecommerce.category.dto.CategoryUpdateRequest;
import com.api.ecommerce.category.entity.Category;
import com.api.ecommerce.category.exception.CategoryAlreadyExistsException;
import com.api.ecommerce.category.repository.CategoryRepository;
import com.api.ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse createCategory(CategoryRequest request) {
        if(categoryRepository.existsByName(request.name())){
            throw new CategoryAlreadyExistsException("Category with name " + request.name() + " already exists");
        }

        Category category = Category.builder()
                .name(request.name())
                .description(request.description())
                .build();

        Category saved  = categoryRepository.save(category);

        return new CategoryResponse(
                saved.getId(),
                saved.getName(),
                saved.getDescription()
        );
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream().map(category -> new CategoryResponse(
                        category.getId(),
                        category.getName(),
                        category.getDescription()
                )).toList();
    }

    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    public CategoryResponse updateCategory(Long id, CategoryUpdateRequest request){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setName(request.name());
        category.setDescription(request.description());
        Category updated = categoryRepository.save(category);

        return new CategoryResponse(
                updated.getId(),
                updated.getName(),
                updated.getDescription()
        );
    }

    public void deleteCategory(Long id) {

        Category category =
                categoryRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"));

        categoryRepository.delete(category);
    }


}
