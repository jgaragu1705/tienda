package com.tienda.tienda.service;

import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.Tag;
import com.tienda.tienda.repository.ProductRepository;
import com.tienda.tienda.repository.TagRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;

    public TagService(TagRepository tagRepository,
                      ProductRepository productRepository) {
        this.tagRepository = tagRepository;
        this.productRepository = productRepository;
    }

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Etiqueta no encontrada con ID: " + id
                ));
    }

    public Tag save(Tag tag) {
        boolean duplicate;

        if (tag.getId() == null) {
            duplicate = tagRepository.existsByNameIgnoreCase(tag.getName());
        } else {
            findById(tag.getId());

            duplicate = tagRepository.existsByNameIgnoreCaseAndIdNot(
                    tag.getName(), tag.getId()
            );
        }

        if (duplicate) {
            throw new DuplicateResourceException(
                    "name",
                    "Ya existe una etiqueta con ese nombre"
            );
        }

        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        Tag tag = findById(id);

        if (productRepository.existsByTags_Id(id)) {
            throw new OperationNotAllowedException(
                    "No se puede eliminar una etiqueta que tiene productos asociados"
            );
        }

        tagRepository.delete(tag);
    }
}