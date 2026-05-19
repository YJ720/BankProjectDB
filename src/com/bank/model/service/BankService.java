package com.bank.model.service;

import com.bank.model.dto.AccountNotFoundException;
import com.bank.model.dto.InsufficientBalanceException;
import com.bank.model.dto.Account;
import com.bank.model.dto.Bank;
import com.bank.model.dto.Member;
import com.bank.model.dto.Transaction;
import java.sql.SQLException;
import java.util.List;

public interface BankService {
    void transfer(String fromAcc, String toAcc, int amount) 
        throws SQLException, AccountNotFoundException, InsufficientBalanceException;
    
    Member getMemberByAccountId(String accId) throws SQLException, AccountNotFoundException;
    void addAccount(Account account, Member member) throws SQLException, Exception;
    void modifyAccount(Account account, Member member) throws SQLException, AccountNotFoundException;
    void removeAccount(String accId) throws SQLException, AccountNotFoundException;
    
    List<Account> getAllAccounts() throws SQLException;

    Account getAccountById(String accId) throws SQLException, AccountNotFoundException;

    List<Bank> getAllBanks() throws SQLException;

    List<Transaction> getAllTransactions();
}