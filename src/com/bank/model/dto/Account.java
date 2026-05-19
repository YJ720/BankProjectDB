package com.bank.model.dto;

public class Account {
    private String accId;    // accid
    private String memId;    // memid
    private String bankCode; // bank_code
    private int balance;     // balance

    public Account() {}

    public Account(String accId, String memId, String bankCode, int balance) {
        this.accId = accId;
        this.memId = memId;
        this.bankCode = bankCode;
        this.balance = balance;
    }

    public String getAccId() { return accId; }
    public void setAccId(String accId) { this.accId = accId; }

    public String getMemId() { return memId; }
    public void setMemId(String memId) { this.memId = memId; }

    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }

    public int getBalance() { return balance; }
    public void setBalance(int balance) { this.balance = balance; }

    @Override
    public String toString() {
        return "Account [accId=" + accId + ", memId=" + memId + ", bankCode=" + bankCode + ", balance=" + balance + "]";
    }
}