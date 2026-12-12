package org.example;

import static java.lang.Math.*;

public class MyClass {
    double a;
    double b;

    @Repeat(times = 2)
    public double sum(double a, double b){
        return a + b;
    }
    public double subtract(double a, double b){
        return  a - b;
    }

    @Repeat(times = 3)
    protected double multiply(double a, double b){
        return a * b;
    }
    protected double divide(double a, double b) throws ArithmeticException{
        return  a / b;
    }

    @Repeat(times = 4)
    private double power(double a, double b){
        return pow(a, b);
    }
    @Repeat(times = 2)
    private double squareRoot(double a){
        return sqrt(a);
    }
    private double absolute(double a){
        return  abs(a);
    }
}
