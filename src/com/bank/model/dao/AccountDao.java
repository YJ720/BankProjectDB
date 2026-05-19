package com.bank.model.dao;

import com.bank.model.dto.Account;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface AccountDao {
	Account selectAccount(Connection conn, String accId) throws SQLException;
	void updateBalance(Connection conn, String accId, int balance) throws SQLException;	
	void insertAccount(Connection conn, Account account) throws SQLException;
    void updateAccount(Connection conn, Account account) throws SQLException;
    void deleteAccount(Connection conn, String accId) throws SQLException;
    
    List<Account> selectAllAccounts(Connection conn) throws SQLException;
}