package com.tienda.tienda.dto;

import com.tienda.tienda.model.Order;

import java.math.BigDecimal;

public record OrderView(Order order, BigDecimal total) {
}
