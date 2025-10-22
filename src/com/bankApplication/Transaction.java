package com.bankApplication;

public class Transaction {
    /*идентификатор операции*/
    private String id;
    /*идентификатор клиента*/
    private int clientId;
    /*сумма*/
    private double amount;
    /*валюта из которой переводим*/
    private String fromCurrency;
    /*валюта в которую переводим*/
    private String toCurrency;
    /*отправитель*/
    private int senderId;
    /*получатель*/
    private int receiverId;

    public Transaction(String id) {
        this.id = id;
    }

    public Transaction(String id, int clientId, double amount) {
        this.id = id;
        this.clientId = clientId;
        this.amount = amount;
    }

    public Transaction(String id, int senderId, int receiverId, double amount) {
        this.id = id;
        this.amount = amount;
        this.senderId = senderId;
        this.receiverId = receiverId;
    }

    public Transaction(String id, int clientId, double amount, String fromCurrency, String toCurrency) {
        this.id = id;
        this.clientId = clientId;
        this.amount = amount;
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
    }

    public String getId() {
        return id;
    }

    public int getClientId() {
        return clientId;
    }

    public double getAmount() {
        return amount;
    }

    public String getFromCurrency() {
        return fromCurrency;
    }

    public String getToCurrency() {
        return toCurrency;
    }

    public int getSenderId() {
        return senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    @Override
    public String toString() {
        return "Transaction{" + "id='" + id + '\'' + '}';
    }
}
