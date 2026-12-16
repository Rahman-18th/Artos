package com.java.kalkulatorkeuangan;

public class Transaction {

    private int id;
    private String type;
    private long amount;
    private String category;
    private String note;
    private String date;
    private long walletId;
    private Long destinationWalletId;

    public Transaction(String type, long amount, String note, String date) {
        this(0, type, amount, "", note, date, 1L, null);
    }

    public Transaction(String type, long amount, String category, String note, String date) {
        this(0, type, amount, category, note, date, 1L, null);
    }

    public Transaction(int id, String type, long amount, String category, String note, String date) {
        this(id, type, amount, category, note, date, 1L, null);
    }

    public Transaction(
            int id,
            String type,
            long amount,
            String category,
            String note,
            String date,
            long walletId,
            Long destinationWalletId
    ) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.walletId = walletId;
        this.destinationWalletId = destinationWalletId;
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

    public long getWalletId() {
        return walletId;
    }

    public Long getDestinationWalletId() {
        return destinationWalletId;
    }
}
