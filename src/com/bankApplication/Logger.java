package com.bankApplication;

public class Logger implements Observer {
    @Override
    public void update(String message) {
        /*Здесь код для логгирования*/
        System.out.printf("Log: Касса %s  %s", Thread.currentThread().getName(), message + "\n");
    }

}
