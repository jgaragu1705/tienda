package com.tienda.tienda.service;

import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.Product;
import com.tienda.tienda.repository.CategoryRepository;
import com.tienda.tienda.repository.OrderItemRepository;
import com.tienda.tienda.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          OrderItemRepository orderItemRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Producto no encontrado con ID: " + id
                ));
    }

    public List<Product> searchProducts(Long categoryId, Long brandId, String q) {
        return productRepository.searchProducts(categoryId, brandId, q);
    }

    public List<Product> findByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    "Categoría no encontrada con ID: " + categoryId
            );
        }

        return productRepository.findByCategory_Id(categoryId);
    }

    public Product save(Product product) {
        if (product.getId() != null) {
            findById(product.getId());
        }

        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = findById(id);

        if (orderItemRepository.existsByProduct_Id(id)) {
            throw new OperationNotAllowedException(
                    "No se puede eliminar un producto que aparece en pedidos"
            );
        }

        productRepository.delete(product);
    }
}