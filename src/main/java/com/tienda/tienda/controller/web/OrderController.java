package com.tienda.tienda.controller.web;

import com.tienda.tienda.dto.OrderForm;
import com.tienda.tienda.dto.OrderView;
import com.tienda.tienda.exception.InsufficientStockException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.model.Order;
import com.tienda.tienda.model.OrderStatus;
import com.tienda.tienda.service.OrderService;
import com.tienda.tienda.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    public OrderController(OrderService orderService,
                           ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping("/pedidos/nuevo")
    public String newOrder(Model model) {
        model.addAttribute("orderForm", new OrderForm());
        model.addAttribute("products", productService.findAll());

        return "orders/new";
    }

    @PostMapping("/pedidos/guardar")
    public String saveOrder(
            @Valid @ModelAttribute("orderForm") OrderForm form,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Introduce cantidades numéricas válidas para los productos."
            );

            return "redirect:/pedidos/nuevo";
        }

        try {
            orderService.createOrder(
                    form.getQuantities(),
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El pedido se ha creado correctamente."
            );

            return "redirect:/pedidos/mis";

        } catch (InsufficientStockException | OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/pedidos/nuevo";
        }
    }

    @GetMapping("/pedidos/mis")
    public String myOrders(Principal principal, Model model) {
        List<Order> orders = orderService.findMyOrders(principal.getName());

        model.addAttribute("orders", toOrderViews(orders));

        return "orders/my";
    }

    @GetMapping("/pedidos")
    public String allOrders(Principal principal, Model model) {
        List<Order> orders = orderService.findAllOrders(principal.getName());

        model.addAttribute("orders", toOrderViews(orders));
        model.addAttribute("statuses", OrderStatus.values());

        return "orders/list";
    }

    @GetMapping("/pedidos/{id}")
    public String detail(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Order order = orderService.findOrderDetail(id, principal.getName());

        model.addAttribute("order", order);
        model.addAttribute("total", orderService.calculateTotal(order));

        return "orders/detail";
    }

    @PostMapping("/pedidos/{id}/cancelar")
    public String cancel(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            orderService.cancelOrder(id, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El pedido se ha cancelado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/pedidos/{id}/estado")
    public String changeStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            orderService.changeStatus(id, status, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El estado del pedido se ha actualizado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pedidos";
    }

    private List<OrderView> toOrderViews(List<Order> orders) {
        List<OrderView> views = new ArrayList<>();

        for (Order order : orders) {
            views.add(new OrderView(
                    order,
                    orderService.calculateTotal(order)
            ));
        }

        return views;
    }
}
