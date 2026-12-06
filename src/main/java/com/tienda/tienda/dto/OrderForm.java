package com.tienda.tienda.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class OrderForm {

    private Map<Long, Integer> quantities = new LinkedHashMap<>();

    public Map<Long, Integer> getQuantities() {
        return quantities;
    }

    public void setQuantities(Map<Long, Integer> quantities) {
        this.quantities = quantities;
    }
}
