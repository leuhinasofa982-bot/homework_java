package org.example;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

public class Main {
    static void main() {
        //1
        oddThread oddThread = new oddThread();

        Runnable evenRunnable = () -> {
            System.out.println("0");
            System.out.println("2");
            System.out.println("4");
            System.out.println("6");
            System.out.println("8");
        };
        Thread evenThread = new Thread(evenRunnable);

        oddThread.start();
        evenThread.start();
        //---------------------------------------------------------------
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
        //--------------------------------------------------------------------
        //3
        ShoeWarehouse warehouse2 = new ShoeWarehouse();

        ExecutorService producerExecutor = Executors.newSingleThreadExecutor();
        Producer exProducer = new Producer(warehouse2, 10);
        producerExecutor.submit(exProducer);

    }
}
