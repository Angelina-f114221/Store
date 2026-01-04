package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class CustomerTask implements Callable<Receipt> {
    private final String customerName;
    private final List<CartItem> cart;
    private final Inventory inventory;

    public CustomerTask(String customerName, List<CartItem> cart, Inventory inventory) {
        this.customerName = customerName;
        this.cart = cart;
        this.inventory = inventory;
    }

    @Override
    public Receipt call() throws Exception {
        String thread = Thread.currentThread().getName();

        Thread.sleep(100);

        boolean ok = inventory.sellCartAllOrNothing(cart);

        List<ReceiptItem> items = new ArrayList<>();
        for (CartItem ci : cart) {
            int sold = ok ? ci.quantity() : 0;
            items.add(new ReceiptItem(ci.product().name(), ci.quantity(), sold));
        }

        return new Receipt(customerName, thread, items);
    }
}

