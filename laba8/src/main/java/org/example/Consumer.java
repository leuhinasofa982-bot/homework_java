package org.example;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class Consumer implements Runnable{
    private final ShoeWarehouse warehouse;

    @Override
    public void run(){
        try {
            for (int i = 1; i <= 5; i++) {
                Order order = warehouse.fulfillOrder();
                System.out.println(Thread.currentThread().getName() +
                        ": " + order);
            }
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
}
