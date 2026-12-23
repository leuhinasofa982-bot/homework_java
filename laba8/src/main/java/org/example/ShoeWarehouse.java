package org.example;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ShoeWarehouse {
    private final int capacity = 3; //на складе заказов, в очереди(необработанные)
    public static final List<String> goodsType = List.of("Nike", "Puma", "Adidas", "New balance");
    private final Queue<Order> orders = new LinkedList<>();

    public synchronized void receiveOrder(Order order) throws InterruptedException {
        while(orders.size() >= capacity){
            wait();
        }
        orders.add(order);
        notifyAll();
    }

    public synchronized Order fulfillOrder() throws InterruptedException{
        while (orders.isEmpty()) {
            wait();
        }
        Order receiveOrder = orders.poll();
        notifyAll();
        return receiveOrder;
    }
}
