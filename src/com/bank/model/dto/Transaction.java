package com.bank.model.dto;

import java.time.LocalDateTime;

public class Transaction {
    private int txId;               // txid
    private String fromAcc;         // fromacc
    private String toAcc;           // toacc
    private int amount;             // amount
    private LocalDateTime txDate;   // txdate

    public Transaction() {}

    public Transaction(int txId, String fromAcc, String toAcc, int amount, LocalDateTime txDate) {
        this.txId = txId;
        this.fromAcc = fromAcc;
        this.toAcc = toAcc;
        this.amount = amount;
        this.txDate = txDate;
    }

    public int getTxId() { return txId; }
    public void setTxId(int txId) { this.txId = txId; }

    public String getFromAcc() { return fromAcc; }
    public void setFromAcc(String fromAcc) { this.fromAcc = fromAcc; }

    public String getToAcc() { return toAcc; }
    public void setToAcc(String toAcc) { this.toAcc = toAcc; }

    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }

    public LocalDateTime getTxDate() { return txDate; }
    public void setTxDate(LocalDateTime txDate) { this.txDate = txDate; }

    @Override
    public String toString() {
        return "Transaction [txId=" + txId + ", fromAcc=" + fromAcc + ", toAcc=" + toAcc + ", amount=" + amount + ", txDate=" + txDate + "]";
    }
}