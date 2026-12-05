package com.tienda.tienda.repository;

import com.tienda.tienda.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
