package com.bank.model.dao;

import com.bank.model.dto.Member;
import com.bank.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberDaoImp implements MemberDao {

    private static MemberDaoImp instance = new MemberDaoImp();
    private MemberDaoImp() {}
    public static MemberDaoImp getInstance() {
        return instance;
    }

    private DBUtil dbUtil = DBUtil.getInstance();

    @Override
    public Member selectMember(Connection conn, String custId) throws SQLException {
        Member member = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String sql = "SELECT custid, name, phone FROM MEMBER WHERE custid = ?";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, custId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                member = new Member(
                    rs.getString("custid"),
                    rs.getString("name"),
                    rs.getString("phone")
                );
            }
        } finally {
            dbUtil.close(rs, pstmt);
        }
        return member;
    }

    @Override
    public void insertMember(Connection conn, Member member) throws SQLException {
        PreparedStatement pstmt = null;
        String sql = "INSERT INTO MEMBER (custid, name, phone) VALUES (?, ?, ?)";
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, member.getCustId());
            pstmt.setString(2, member.getName());
            pstmt.setString(3, member.getPhone());
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }

    @Override
    public void updateMember(Connection conn, Member member) throws SQLException {
        PreparedStatement pstmt = null;
        String sql = "UPDATE MEMBER SET name = ?, phone = ? WHERE custid = ?";
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getPhone());
            pstmt.setString(3, member.getCustId());
            pstmt.executeUpdate();
        } finally {
            dbUtil.close(pstmt);
        }
    }
}