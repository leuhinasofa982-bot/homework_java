package org.example;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouse {
    private final int capacity = 3; //на складе заказов, в очереди(необработанные)
    public static final List<String> goodsType = List.of("Nike", "Puma", "Adidas", "New balance");
    private final Queue<Order> orders = new LinkedList<>();
    private final ExecutorService consumerExecutor = Executors.newFixedThreadPool(2);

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
    //-----------------------------------------------------------------------------------
    public void poolAdd(Consumer consumer1, Consumer consumer2) {
        consumerExecutor.submit(consumer1);
        consumerExecutor.submit(consumer2);
    }
    public void shutdown(){
        consumerExecutor.shutdown();
    }
    public void shutdownNow() {
        consumerExecutor.shutdownNow();
    }
    public boolean awaitTermination() throws InterruptedException{
        return consumerExecutor.awaitTermination(1, TimeUnit.MINUTES);
    }
}
