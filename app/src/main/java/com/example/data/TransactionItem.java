package com.example.data;

public class TransactionItem {
    private final int id;
    private final String title;
    private final double amount;
    private final String type; // "INCOME" or "EXPENSE"
    private final String category;
    private final long date;
    private final String note;

    public TransactionItem(int id, String title, double amount, String type, String category, long date, String note) {
        this.id = id;
        this.title = title == null ? "" : title;
        this.amount = amount;
        this.type = type == null ? "EXPENSE" : type;
        this.category = category == null ? "অন্যান্য" : category;
        this.date = date;
        this.note = note == null ? "" : note;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public double getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public long getDate() {
        return date;
    }

    public String getNote() {
        return note;
    }
}
