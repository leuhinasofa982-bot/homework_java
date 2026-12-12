package org.example;

public class Main {
    static void main() {
        try {
            Invoker invoker = new Invoker();
            invoker.runMethods();
        } catch(Exception e){
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}