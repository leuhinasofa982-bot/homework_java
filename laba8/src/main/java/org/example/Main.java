package org.example;

import java.util.concurrent.*;

public class Main {
    static void main(String[] args)
            throws InterruptedException {
        if (args.length == 0) {
            System.out.println("Укажите номер задания: 1, 2 или 3");
            return;
        }

        switch (args[0]) {
            case "1" -> task1();
            case "2" -> task2();
            case "3" -> task3();
            default -> System.out.println("Неизвестное задание");
        }
    }
    //----------------------------------------------------------------
    private static void task1() throws InterruptedException {
        //1
        Thread evenThread = new EvenThread();

        Runnable oddRunnable = () -> {
            for (int i = 1; i < 10; i += 2) {
                System.out.println(i);
            }
        };

        Thread oddThread = new Thread(oddRunnable);

        evenThread.start();
        oddThread.start();
    }

    private static void task2() throws InterruptedException {
        //2
        ShoeWarehouse warehouse = new ShoeWarehouse();
        Producer producer = new Producer(warehouse, 10);
        Consumer consumer1 = new Consumer(warehouse);
        Consumer consumer2 = new Consumer(warehouse);

        Thread producerThread = new Thread(producer, "Producer");
        Thread consumer1Thread = new Thread(consumer1, "Consumer1");
        Thread consumer2Thread = new Thread(consumer2, "Consumer2");

        producerThread.start();
        consumer1Thread.start();
        consumer2Thread.start();

        producerThread.join();
        consumer1Thread.join();
        consumer2Thread.join();
    }

    private static void task3() {
        //3
        ShoeWarehouse warehouse2 = new ShoeWarehouse();

        ExecutorService producerExecutor = Executors.newSingleThreadExecutor();
        Producer exProducer = new Producer(warehouse2, 10);
        producerExecutor.submit(exProducer);

        Consumer exConsumer1 = new Consumer(warehouse2);
        Consumer exConsumer2 = new Consumer(warehouse2);
        warehouse2.poolAdd(exConsumer1, exConsumer2);

        producerExecutor.shutdown();
        warehouse2.shutdown();

        try {
            boolean producerFinished =
                    producerExecutor.awaitTermination(1, TimeUnit.MINUTES);

            boolean consumersFinished =
                    warehouse2.awaitTermination();

            if (producerFinished && consumersFinished) {
                System.out.println("Все задачи завершены");
            } else {
                System.out.println("Время ожидания истекло");
                producerExecutor.shutdownNow();
                warehouse2.shutdownNow();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            producerExecutor.shutdownNow();
            warehouse2.shutdownNow();
        }
    }
}
