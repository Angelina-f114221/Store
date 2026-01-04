package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws Exception {

        Product bread = new Product("Bread");
        Product milk = new Product("Milk");
        Product cheese = new Product("Cheese");
        Product apples = new Product("Apples");

        Inventory inventory = new Inventory(Map.of(
                bread, 30,
                milk, 20,
                cheese, 15,
                apples, 40
        ));

        List<List<CartItem>> carts = List.of(
                List.of(new CartItem(bread, 2), new CartItem(milk, 1)),
                List.of(new CartItem(cheese, 2), new CartItem(apples, 5)),
                List.of(new CartItem(bread, 4), new CartItem(apples, 2)),
                List.of(new CartItem(milk, 3)),
                List.of(new CartItem(apples, 10)),
                List.of(new CartItem(cheese, 1), new CartItem(milk, 2)),
                List.of(new CartItem(bread, 6)),
                List.of(new CartItem(milk, 4), new CartItem(apples, 3)),
                List.of(new CartItem(cheese, 4)),
                List.of(new CartItem(bread, 1), new CartItem(milk, 1), new CartItem(apples, 1))
        );

        ExecutorService pool = Executors.newFixedThreadPool(4);

        List<Future<Receipt>> futures = new ArrayList<>();
        for (int i = 0; i < carts.size(); i++) {
            CustomerTask task = new CustomerTask("Customer-" + (i + 1), carts.get(i), inventory);
            futures.add(pool.submit(task));
        }

        for (Future<Receipt> f : futures) {
            Receipt r = f.get();
            System.out.println("=== " + r.customerName() + " | " + r.threadName() + " ===");
            r.items().forEach(it ->
                    System.out.println(it.productName() + " requested=" + it.requestedQty() + " sold=" + it.soldQty())
            );
        }

        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println();
        System.out.println("=== Final stock in store ===");
        inventory.snapshot().forEach((p, q) -> System.out.println(p.name() + ": " + q));
    }
}
