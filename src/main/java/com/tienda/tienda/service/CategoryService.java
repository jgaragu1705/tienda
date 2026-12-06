package com.tienda.tienda.service;

import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.Category;
import com.tienda.tienda.repository.CategoryRepository;
import com.tienda.tienda.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + id
                ));
    }

    public Category save(Category category) {
        boolean duplicate;

        if (category.getId() == null) {
            duplicate = categoryRepository.existsByNameIgnoreCase(category.getName());
        } else {
            findById(category.getId());

            duplicate = categoryRepository.existsByNameIgnoreCaseAndIdNot(
                    category.getName(), category.getId()
            );
        }

        if (duplicate) {
            throw new DuplicateResourceException(
                    "name",
                    "Ya existe una categoría con ese nombre"
            );
        }

        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        Category category = findById(id);

        if (productRepository.existsByCategory_Id(id)) {
            throw new OperationNotAllowedException(
                    "No se puede eliminar una categoría que tiene productos asociados"
            );
        }

        categoryRepository.delete(category);
    }
}