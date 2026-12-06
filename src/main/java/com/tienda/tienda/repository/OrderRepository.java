package com.tienda.tienda.repository;

import com.tienda.tienda.model.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items")
    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);

    @Override
    @EntityGraph(attributePaths = {"items", "user"})
    List<Order> findAll(Sort sort);

    @EntityGraph(attributePaths = {"items", "items.product", "user"})
    Optional<Order> findWithDetailsById(Long id);
}
