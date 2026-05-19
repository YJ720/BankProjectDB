package com.bank.model.dao;

import com.bank.model.dto.Transaction;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface TransactionDao {
    // 이체 내역 기록
	void insertTransaction(Connection conn, String fromAcc, String toAcc, int amount) throws SQLException;

	List<Transaction> selectAllTransactions(Connection conn) throws SQLException;
}