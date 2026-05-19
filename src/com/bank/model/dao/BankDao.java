package com.bank.model.dao;

import com.bank.model.dto.Bank;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface BankDao {
    // 전체 은행 목록 조회
	List<Bank> selectAllBanks(Connection conn) throws SQLException;
}