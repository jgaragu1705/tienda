package com.tienda.tienda.service;

import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.Brand;
import com.tienda.tienda.repository.BrandRepository;
import com.tienda.tienda.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public BrandService(BrandRepository brandRepository,
                        ProductRepository productRepository) {
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
    }

    public List<Brand> findAll() {
        return brandRepository.findAll();
    }

    public Brand findById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Marca no encontrada con ID: " + id
                ));
    }

    public Brand save(Brand brand) {
        boolean duplicate;

        if (brand.getId() == null) {
            duplicate = brandRepository.existsByNameIgnoreCase(brand.getName());
        } else {
            findById(brand.getId());

            duplicate = brandRepository.existsByNameIgnoreCaseAndIdNot(
                    brand.getName(), brand.getId()
            );
        }

        if (duplicate) {
            throw new DuplicateResourceException(
                    "name",
                    "Ya existe una marca con ese nombre"
            );
        }

        return brandRepository.save(brand);
    }

    public void delete(Long id) {
        Brand brand = findById(id);

        if (productRepository.existsByBrand_Id(id)) {
            throw new OperationNotAllowedException(
                    "No se puede eliminar una marca que tiene productos asociados"
            );
        }

        brandRepository.delete(brand);
    }
}