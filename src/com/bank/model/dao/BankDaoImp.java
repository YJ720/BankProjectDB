package com.bank.model.dao;

import com.bank.model.dto.Bank;
import com.bank.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BankDaoImp implements BankDao {

    private static BankDaoImp instance = new BankDaoImp();
    private BankDaoImp() {}
    public static BankDaoImp getInstance() {
        return instance;
    }

    private DBUtil dbUtil = DBUtil.getInstance();

    @Override
    public List<Bank> selectAllBanks(Connection conn) throws SQLException {
        List<Bank> bankList = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String sql = "SELECT bank_code, bank_name FROM BANK";

        try {
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Bank bank = new Bank(
                    rs.getString("bank_code"),
                    rs.getString("bank_name")
                );
                bankList.add(bank);
            }
        } finally {
            dbUtil.close(rs, pstmt);
        }
        return bankList;
    }
}