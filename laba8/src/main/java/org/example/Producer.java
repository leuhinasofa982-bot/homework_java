package org.example;

import lombok.AllArgsConstructor;

import java.util.concurrent.ThreadLocalRandom;

@AllArgsConstructor
public class Producer implements Runnable{
    private final ShoeWarehouse warehouse;
    private final int count; //количество заказов нужно создать

    @Override
    public void run(){
        try {
            for (int i = 1; i <= count; i++) {
                int type = ThreadLocalRandom.current().nextInt(ShoeWarehouse.goodsType.size());
                int amount = ThreadLocalRandom.current().nextInt(1, 11);
                Order order = new Order(i, ShoeWarehouse.goodsType.get(type), amount);
                warehouse.receiveOrder(order);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            //поток прервали со стороны во время ожидания,
            //выбросилось исключение, которое поймали в catch
            //прерываем создание заказов
        }
    }
}
