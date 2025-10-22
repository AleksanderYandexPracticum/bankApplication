package com.bankApplication;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        /*Создаем банк*/
        Bank bank = new Bank();
        /*Создаем наблюдателя для отправки сообщений*/
        bank.addObserver(new Logger());

        /*Создание клиентов*/
        bank.getClients().put(1, new Client(1, 3000, "USD"));
        bank.getClients().put(2, new Client(2, 2000, "RUB"));
        bank.getClients().put(3, new Client(3, 5000, "GBR"));
        bank.getClients().put(4, new Client(4, 7000, "EUR"));

        /*Курсы валют*/
        bank.getExchangeRates().put("EUR", 0.9);
        bank.getExchangeRates().put("USD", 1.0);
        bank.getExchangeRates().put("RUB", 80.0);
        bank.getExchangeRates().put("JPY", 20.0);
        bank.getExchangeRates().put("GBR", 0.6);

        /*Создание операций*/
        for (int i = 1; i < 5; i++) {
            bank.addTransaction(new Transaction("deposit", i, 300.0));
            bank.addTransaction(new Transaction("withdraw", i, 500.0));
            bank.addTransaction(new Transaction("transferFunds", i, i != 4 ? i + 1 : 1, 60.0));
            switch (i) {
                case 1:
                    bank.addTransaction(new Transaction("exchangeCurrency", i, 300, "EUR", "RUB"));
                    break;
                case 2:
                    bank.addTransaction(new Transaction("exchangeCurrency", i, 300, "USD", "RUB"));
                    break;
                case 3:
                    bank.addTransaction(new Transaction("exchangeCurrency", i, 300, "EUR", "GBR"));
                    break;
                case 4:
                    bank.addTransaction(new Transaction("exchangeCurrency", i, 300, "JPY", "USD"));
                    break;
            }
        }


        Thread.sleep(1000);

        /*Остановка потоков*/
        for (Cashier cashier : bank.getCashiers()) {
            cashier.stopCashier();
            System.out.println("Сигнал послан на прерывание");
        }
        bank.executor.shutdown();

        System.out.println("Конец Main потока");
    }
}
