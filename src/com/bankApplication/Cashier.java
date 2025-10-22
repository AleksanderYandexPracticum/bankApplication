package com.bankApplication;

import java.math.BigDecimal;
import java.math.RoundingMode;

class Cashier extends Thread {
    /* флаг завершения работы */
    private volatile boolean active = true;
    /*идентификатор кассы*/
    private int id;
    /*Название банка*/
    private Bank bank;

    public Cashier(int id, Bank bank) {
        this.id = id;
        this.bank = bank;

    }

    /* положить на депозит */
    private void deposit(int clientId, double amount) {
        synchronized (bank.getClients().get(clientId)) {
            double oldBalance = bank.getClients().get(clientId).getBalance();
            double newBalance = oldBalance + amount;
            bank.getClients().get(clientId).setBalance(newBalance);
            bank.notifyObservers(
                    "Клиент clientId = " + clientId
                            + "   Положил на счёт сумму= " + amount
                            + "   Новый баланс=  " + newBalance
                            + "   Валюта = " + bank.getClients().get(clientId).getCurrency());
        }

    }

    /* снятие денег */
    private void withdraw(int clientId, double amount) {

        double oldBalance = bank.getClients().get(clientId).getBalance();
        double newBalance = oldBalance - amount;
        bank.getClients().get(clientId).setBalance(newBalance);
        bank.notifyObservers(
                "Клиент clientId = " + clientId
                        + "   Снял со счёта сумму= " + amount
                        + "   Новый баланс=  " + newBalance
                        + "   Валюта = " + bank.getClients().get(clientId).getCurrency());

    }

    /* обработкка транзакции, каждая касса в отдельном потоке */
    private void transferFunds(int senderId, int receiverId, double amount) {
        double receiverBalance = bank.getClients().get(receiverId).getBalance();
        bank.getClients().get(receiverId).setBalance(receiverBalance + amount);
        bank.notifyObservers(
                "Клиент senderId = " + senderId
                        + "   Перевёл сумму= " + BigDecimal.valueOf(amount).setScale(1, RoundingMode.HALF_UP)
                        + "   Из валюты = " + bank.getClients().get(senderId).getCurrency()
                        + "   Клиенту receiverId = " + receiverId
                        + "   В валюту = " + bank.getClients().get(receiverId).getCurrency()
                        + "   Новый баланс senderId =  " + BigDecimal.valueOf(bank.getClients().get(senderId).getBalance()).setScale(1, RoundingMode.HALF_UP)
                        + "   Новый баланс receiverId =  " + BigDecimal.valueOf(bank.getClients().get(receiverId).getBalance()).setScale(1, RoundingMode.HALF_UP));
    }

    /* обмен валюты */
    private double exchangeCurrency(int clientId, String fromCurrency, String toCurrency, double amount) {

        double fCurrency = bank.getExchangeRates().get(fromCurrency);
        double tCurrency = bank.getExchangeRates().get(toCurrency);
        double result = (amount / fCurrency) * tCurrency;
        bank.notifyObservers(
                "Клиент clientId = " + clientId
                        + "   Перевёл сумму= " + BigDecimal.valueOf(amount).setScale(1, RoundingMode.HALF_UP)
                        + "   Из валюты = " + fromCurrency
                        + "   В валюту = " + toCurrency);
        return result;
    }

    @Override
    public void run() {

        while (active) {   // active   почему????
            try {
                Transaction transaction = bank.getTransaction().take();

                switch (transaction.getId()) {
                    case "deposit":
                        deposit(transaction.getClientId(), transaction.getAmount());
                        break;
                    case "withdraw":
                        synchronized (this) {
                            if (checkBalanceForTransaction(transaction)) {
                                System.out.println("Нехватает средств для проведения операции!!!");
                                break;
                            }
                            withdraw(transaction.getClientId(), transaction.getAmount());
                        }
                        break;
                    case "transferFunds":
                        synchronized (this) {
                            if (checkBalanceForTransaction(transaction)) {
                                System.out.println("Нехватает средств для проведения операции!!!");
                                break;
                            }
                            String senderCurrency = bank.getClients().get(transaction.getSenderId()).getCurrency();
                            String receiverCurrency = bank.getClients().get(transaction.getReceiverId()).getCurrency();
                            double senderBalance = bank.getClients().get(transaction.getSenderId()).getBalance();
                            if (senderCurrency.equals(receiverCurrency)) {
                                bank.getClients().get(transaction.getSenderId()).setBalance(senderBalance - transaction.getAmount());
                                transferFunds(transaction.getSenderId(), transaction.getReceiverId(), transaction.getAmount());
                            } else {
                                double amountTransferInReceiverCurrency = exchangeCurrency(
                                        transaction.getSenderId(), senderCurrency, receiverCurrency, transaction.getAmount());
                                bank.getClients().get(transaction.getSenderId()).setBalance(senderBalance - transaction.getAmount());
                                transferFunds(transaction.getSenderId(), transaction.getReceiverId(), amountTransferInReceiverCurrency);
                            }
                        }
                        break;
                    case "exchangeCurrency":
                        synchronized (this) {
                            if (checkBalanceForTransaction(transaction)) {
                                System.out.println("Нехватает средств для проведения операции!!!");
                                break;
                            }
                            double amountTransferInReceiverCurrency = exchangeCurrency(
                                    transaction.getClientId(), transaction.getFromCurrency(), transaction.getToCurrency(), transaction.getAmount());
                            System.out.println("Обмен валюты произведен, сумма в новой валюте = "
                                    + BigDecimal.valueOf(amountTransferInReceiverCurrency).setScale(1, RoundingMode.HALF_UP));
                        }
                        break;
                    default:
                        System.out.println("НЕТ такой операции в банке");
                        break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stopCashier() {
        this.active = false;
        this.interrupt();
    }

    /* проверка наличия денег на счету */
    private boolean checkBalanceForTransaction(Transaction transaction) {
        if (!transaction.getId().equals("transferFunds")) {
            if (bank.getClients().get(transaction.getClientId()).getBalance() < transaction.getAmount()) {
                return true;
            } else return bank.getClients().get(transaction.getClientId()).getBalance() == 0;
        } else {
            if (bank.getClients().get(transaction.getSenderId()).getBalance() < transaction.getAmount()) {
                return true;
            } else return bank.getClients().get(transaction.getSenderId()).getBalance() == 0;
        }
    }
}

