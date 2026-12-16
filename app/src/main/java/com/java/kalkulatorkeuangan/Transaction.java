package com.java.kalkulatorkeuangan;

public class Transaction {

    private int id;
    private String type;
    private long amount;
    private String category;
    private String note;
    private String date;

    public Transaction(String type, long amount, String note, String date) {
        this(0, type, amount, "", note, date);
    }

    public Transaction(String type, long amount, String category, String note, String date) {
        this(0, type, amount, category, note, date);
    }

    public Transaction(int id, String type, long amount, String category, String note, String date) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getNote() {
        return note;
    }

    public String getDate() {
        return date;
    }
}
