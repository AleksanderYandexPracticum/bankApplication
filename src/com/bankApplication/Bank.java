package com.bankApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

class Bank {
    private List<Observer> observers = new ArrayList<>();

    /* информация о клиентах */
    private ConcurrentHashMap<Integer, Client> clients = new ConcurrentHashMap<>();

    /* информация о кассах */
    private List<Cashier> cashiers = new ArrayList<>();

    /* информация о курсе валюты */
    private final Map<String, Double> exchangeRates = new ConcurrentHashMap<>();

    /* информация о операциях */
    private Queue<Transaction> queueTransaction = new LinkedBlockingQueue<>();

    public ScheduledThreadPoolExecutor executor;

    public Bank() {

        /* Периодическая смена курса валюты */
        this.executor = new ScheduledThreadPoolExecutor(1);
        executor.scheduleAtFixedRate(
                () -> {
                    /* Здесь обновляются курсы валют */

                    for (Map.Entry<String, Double> stringDoubleEntry : exchangeRates.entrySet()) {
                        exchangeRates.put(stringDoubleEntry.getKey(), (double) Math.round(Math.random() * 100));
                    }
                    System.out.println("Произошло изменение курса валют!!!!!");
                }, 0, 1, TimeUnit.SECONDS);

        /* Добавление касс */
        for (int i = 1; i < 5; i++) {
            getCashiers().add(new Cashier(i, this));
        }

        /* Запускаем потоки-кассы для обработки очереди */
        for (Cashier cashier : cashiers) {
            cashier.start();
        }
    }

    /* Добавление тразакции в очередь */
    public void addTransaction(Transaction transaction) {
        queueTransaction.add(transaction);
    }

    /* Получение очереди тразакций */
    public LinkedBlockingQueue<Transaction> getTransaction() {
        return (LinkedBlockingQueue) queueTransaction;
    }

    /* Получение списка клиетов */
    public ConcurrentHashMap<Integer, Client> getClients() {
        return clients;
    }

    /* Получение списка касс */
    public List<Cashier> getCashiers() {
        return cashiers;
    }

    /* Получение курсов валют */
    public Map<String, Double> getExchangeRates() {
        return exchangeRates;
    }

    /* Добавление слушателя */
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    /* Расылка сообщений слушателям */
    public void notifyObservers(String message) {
        for (Observer o : observers) {
            o.update(message);
        }
    }
}
