package com.bank.model.dao;

import com.bank.model.dto.Transaction;
import com.bank.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDaoImp implements TransactionDao {

    private static TransactionDaoImp instance = new TransactionDaoImp();
    private TransactionDaoImp() {}
    public static TransactionDaoImp getInstance() {
        return instance;
    }

    private DBUtil dbUtil = DBUtil.getInstance();

    @Override
    public void insertTransaction(Connection conn, String fromAcc, String toAcc, int amount) throws SQLException {
        PreparedStatement pstmt = null;
        String sql = "INSERT INTO TRANSACTION_HISTORY (fromacc, toacc, amount) VALUES (?, ?, ?)";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, fromAcc);
            pstmt.setString(2, toAcc);
            pstmt.setInt(3, amount);
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }

    @Override
    public List<Transaction> selectAllTransactions(Connection conn) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String sql = "SELECT txid, fromacc, toacc, amount, txdate FROM TRANSACTION_HISTORY ORDER BY txdate DESC";

        try {
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("txdate");
                LocalDateTime txDate = ts != null ? ts.toLocalDateTime() : null;
                list.add(new Transaction(
                        rs.getInt("txid"),
                        rs.getString("fromacc"),
                        rs.getString("toacc"),
                        rs.getInt("amount"),
                        txDate
                ));
            }
        } finally {
            dbUtil.close(rs, pstmt);
        }
        return list;
    }
}