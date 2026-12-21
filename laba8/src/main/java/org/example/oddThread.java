package org.example;

public class oddThread extends Thread{
    @Override
    public void run(){
        System.out.println("1");
        System.out.println("3");
        System.out.println("5");
        System.out.println("7");
        System.out.println("9");
    }
}
