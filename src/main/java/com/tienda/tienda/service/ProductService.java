package com.tienda.tienda.service;

import com.tienda.tienda.dto.ProductForm;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.Brand;
import com.tienda.tienda.model.Category;
import com.tienda.tienda.model.Product;
import com.tienda.tienda.model.Tag;
import com.tienda.tienda.repository.BrandRepository;
import com.tienda.tienda.repository.CategoryRepository;
import com.tienda.tienda.repository.OrderItemRepository;
import com.tienda.tienda.repository.ProductRepository;
import com.tienda.tienda.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final TagRepository tagRepository;

    public ProductService(ProductRepository productRepository,
                          OrderItemRepository orderItemRepository,
                          CategoryRepository categoryRepository,
                          BrandRepository brandRepository,
                          TagRepository tagRepository) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.tagRepository = tagRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findWithRelationsById(id)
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

    @Transactional
    public Product save(ProductForm form) {
        Product product;

        if (form.getId() != null) {
            product = findById(form.getId());
        } else {
            product = new Product();
        }

        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + form.getCategoryId()
                ));

        Brand brand = brandRepository.findById(form.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Marca no encontrada con ID: " + form.getBrandId()
                ));

        List<Long> tagIds = form.getTagIds();
        Set<Tag> tags = new HashSet<>();

        if (tagIds != null && !tagIds.isEmpty()) {
            List<Tag> foundTags = tagRepository.findAllById(tagIds);

            Set<Long> requestedIds = new HashSet<>(tagIds);

            if (foundTags.size() != requestedIds.size()) {
                throw new ResourceNotFoundException(
                        "Una o varias etiquetas seleccionadas no existen"
                );
            }

            tags.addAll(foundTags);
        }

        product.setName(form.getName());
        product.setDescription(form.getDescription());
        product.setPrice(form.getPrice());
        product.setStock(form.getStock());
        product.setCategory(category);
        product.setBrand(brand);
        product.setTags(tags);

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
