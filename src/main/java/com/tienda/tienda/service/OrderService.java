package com.tienda.tienda.service;

import com.tienda.tienda.exception.InsufficientStockException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.AppUser;
import com.tienda.tienda.model.Order;
import com.tienda.tienda.model.OrderItem;
import com.tienda.tienda.model.OrderStatus;
import com.tienda.tienda.model.Product;
import com.tienda.tienda.repository.OrderRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final UserService userService;

    public OrderService(OrderRepository orderRepository,
                        ProductService productService,
                        UserService userService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.userService = userService;
    }

    public Order createOrder(Map<Long, Integer> quantities,
                             String authenticatedUsername) {
        AppUser user = userService.findByUsername(authenticatedUsername);

        if (quantities == null || quantities.isEmpty()) {
            throw new OperationNotAllowedException(
                    "El pedido debe contener al menos un producto"
            );
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Integer quantity = entry.getValue();

            if (quantity == null || quantity == 0) {
                continue;
            }

            if (quantity < 0) {
                throw new OperationNotAllowedException(
                        "La cantidad de un producto no puede ser negativa"
                );
            }

            Product product = productService.findById(entry.getKey());

            if (product.getStock() < quantity) {
                throw new InsufficientStockException(
                        "Stock insuficiente para el producto "
                                + product.getName()
                                + ". Stock disponible: "
                                + product.getStock()
                );
            }

            product.setStock(product.getStock() - quantity);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());

            order.addItem(item);
        }

        if (order.getItems().isEmpty()) {
            throw new OperationNotAllowedException(
                    "El pedido debe contener al menos un producto"
            );
        }

        return orderRepository.save(order);
    }

    public BigDecimal calculateTotal(Order order) {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : order.getItems()) {
            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(subtotal);
        }

        return total;
    }

    public List<Order> findMyOrders(String authenticatedUsername) {
        AppUser user = userService.findByUsername(authenticatedUsername);

        return orderRepository.findByUser_IdOrderByCreatedAtDesc(user.getId());
    }

    public List<Order> findAllOrders(String authenticatedUsername) {
        AppUser user = userService.findByUsername(authenticatedUsername);

        if (!isManagerOrAdmin(user)) {
            throw new AccessDeniedException(
                    "No tienes permiso para consultar todos los pedidos"
            );
        }

        return orderRepository.findAll();
    }

    public Order findOrderDetail(Long orderId,
                                 String authenticatedUsername) {
        Order order = findOrder(orderId);
        AppUser user = userService.findByUsername(authenticatedUsername);

        boolean isOwner = order.getUser().getUsername()
                .equals(user.getUsername());

        if (!isOwner && !isManagerOrAdmin(user)) {
            throw new AccessDeniedException(
                    "No tienes permiso para consultar este pedido"
            );
        }

        return order;
    }

    public Order changeStatus(Long orderId,
                              OrderStatus newStatus,
                              String authenticatedUsername) {
        AppUser user = userService.findByUsername(authenticatedUsername);

        if (!isManagerOrAdmin(user)) {
            throw new AccessDeniedException(
                    "No tienes permiso para modificar el estado de los pedidos"
            );
        }

        Order order = findOrder(orderId);

        boolean validTransition =
                (order.getStatus() == OrderStatus.PENDING
                        && newStatus == OrderStatus.CONFIRMED)
                ||
                (order.getStatus() == OrderStatus.CONFIRMED
                        && newStatus == OrderStatus.SHIPPED);

        if (!validTransition) {
            throw new OperationNotAllowedException(
                    "No se permite realizar ese cambio de estado"
            );
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }

    public Order cancelOrder(Long orderId,
                             String authenticatedUsername) {
        Order order = findOrder(orderId);
        AppUser user = userService.findByUsername(authenticatedUsername);

        boolean isOwner = order.getUser().getUsername()
                .equals(user.getUsername());

        if (!isOwner && !isManagerOrAdmin(user)) {
            throw new AccessDeniedException(
                    "No tienes permiso para cancelar este pedido"
            );
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OperationNotAllowedException(
                    "Solo se pueden cancelar pedidos pendientes"
            );
        }

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();

            product.setStock(product.getStock() + item.getQuantity());
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido no encontrado con ID: " + orderId
                ));
    }

    private boolean isManagerOrAdmin(AppUser user) {
        return userService.hasRole(user, "GESTOR")
                || userService.hasRole(user, "ADMIN");
    }
}
