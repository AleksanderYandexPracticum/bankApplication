#Многопоточное приложение имитирующее работу банковских касс

Запуск приложения осуществялется через class Main

В классе **class Main** создаётся объект типа **Bank**,
добавляется в качестве слушателя **Logger**,
создаются клиенты **Client**, курсы валют **Map<String, Double> exchangeRates** и операции **Transaction**.  

При желании количество касс можно увеличить, а также добавить валюты, клиентов и операции.

...
 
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
            .
            .
            .
          
...

**Компоненты**
1. Клиент - **class Client**: объект с уникальным ID, суммой денег, и валютой.
2. Касса - **class Cashier**: обработчик транзакций, каждая касса работает в отдельном потоке.
3. Банк - **class Bank**: хранит информацию о всех клиентах и кассах, а также курсах валют.

___В приложении:___
1. Присутствует функциональность для обмена валют: 
**private double exchangeCurrency(int clientId, String fromCurrency, String toCurrency, double amount)**.
2. Реализованы переводы между клиентами: 
**private void transferFunds(int senderId, int receiverId, double amount)**.
3. Используется **ScheduledThreadPoolExecutor** для автоматического обновления курсов валют.
4. Реализована очередь транзакций, которая обрабатывается асинхронно.
5. Применён паттерн **Observer** для логгирования.

__Методы class Cashier__
-

...

    /* положить на депозит */
    private void deposit(int clientId, double amount) {...}
    
    /*метод для снятия денег*/
    private void withdraw(int clientId, double amount) {...}
    
    /* обработкка транзакции, каждая касса в отдельном потоке */
    private void transferFunds(int senderId, int receiverId, double amount) {...}
    
    /* обмен валюты */
    private double exchangeCurrency(int clientId, String fromCurrency, String toCurrency, double amount) {...}
...


 __Методы class Bank__
 -
 
 ...
    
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
 ...
 
