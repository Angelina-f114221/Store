package org.example;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventory {
    private final Map<Product, Integer> stock = new LinkedHashMap<>();

    public Inventory(Map<Product, Integer> initialStock) {
        stock.putAll(initialStock);
    }

    public synchronized boolean sellCartAllOrNothing(List<CartItem> cart) {
        for (CartItem item : cart) {
            int available = stock.getOrDefault(item.product(), 0);
            if (available < item.quantity()) {
                return false;
            }
        }
        for (CartItem item : cart) {
            int available = stock.getOrDefault(item.product(), 0);
            stock.put(item.product(), available - item.quantity());
        }
        return true;
    }

    public synchronized Map<Product, Integer> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(stock));
    }
}

