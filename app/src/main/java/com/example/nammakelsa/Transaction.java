package com.example.nammakelsa;

public class Transaction {
    private String title;
    private String amount;
    private String date;
    private String location;
    private boolean isIncome;

    public Transaction(String title, String amount, String date, boolean isIncome) {
        this(title, amount, date, "", isIncome);
    }

    public Transaction(String title, String amount, String date, String location, boolean isIncome) {
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.location = location;
        this.isIncome = isIncome;
    }

    public String getTitle() { return title; }
    public String getAmount() { return amount; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public boolean isIncome() { return isIncome; }
}
