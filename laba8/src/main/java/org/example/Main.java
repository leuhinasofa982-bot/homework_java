package org.example;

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
        //2

    }
}
