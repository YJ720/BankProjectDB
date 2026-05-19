package com.bank.model.dao;

import com.bank.model.dto.Account;
import com.bank.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDaoImp implements AccountDao {

    private static AccountDaoImp instance = new AccountDaoImp();
    private AccountDaoImp() {}
    public static AccountDaoImp getInstance() { return instance; }

    private DBUtil dbUtil = DBUtil.getInstance();

    @Override
    public Account selectAccount(Connection conn, String accId) throws SQLException {
        Account account = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String sql = "SELECT accid, memid, bank_code, balance FROM ACCOUNT WHERE accid = ?";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                account = new Account(
                    rs.getString("accid"),
                    rs.getString("memid"),
                    rs.getString("bank_code"),
                    rs.getInt("balance")
                );
            }
        } finally {
            dbUtil.close(rs, pstmt);
        }
        return account;
    }

    @Override
    public void updateBalance(Connection conn, String accId, int balance) throws SQLException {
        PreparedStatement pstmt = null;
        String sql = "UPDATE ACCOUNT SET balance = ? WHERE accid = ?";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, balance);
            pstmt.setString(2, accId);
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }
    
    @Override
    public void insertAccount(Connection conn, Account account) throws SQLException {
        PreparedStatement pstmt = null;
        String sql = "INSERT INTO ACCOUNT (accid, memid, bank_code, balance) VALUES (?, ?, ?, ?)";
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, account.getAccId());
            pstmt.setString(2, account.getMemId());
            pstmt.setString(3, account.getBankCode());
            pstmt.setInt(4, account.getBalance());
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }

    @Override
    public void updateAccount(Connection conn, Account account) throws SQLException {
        PreparedStatement pstmt = null;
        // 계좌번호(accid)를 제외한 고객ID, 은행코드, 잔액을 수정할 수 있도록 작성
        String sql = "UPDATE ACCOUNT SET memid = ?, bank_code = ?, balance = ? WHERE accid = ?";
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, account.getMemId());
            pstmt.setString(2, account.getBankCode());
            pstmt.setInt(3, account.getBalance());
            pstmt.setString(4, account.getAccId());
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }

    @Override
    public void deleteAccount(Connection conn, String accId) throws SQLException {
        PreparedStatement pstmt = null;
        String sql = "DELETE FROM ACCOUNT WHERE accid = ?";
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accId);
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }
    
    @Override
    public List<Account> selectAllAccounts(Connection conn) throws SQLException {
        List<Account> list = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String sql = "SELECT accid, memid, bank_code, balance FROM ACCOUNT";
        try {
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Account(
                    rs.getString("accid"),
                    rs.getString("memid"),
                    rs.getString("bank_code"),
                    rs.getInt("balance")
                ));
            }
        } finally {
            dbUtil.close(rs, pstmt);
        }
        return list;
    }
}