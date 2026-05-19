package com.bank.model.dao;

import com.bank.model.dto.Member;
import java.sql.Connection;
import java.sql.SQLException;

public interface MemberDao {
    // 고객 ID로 회원 정보 조회
	Member selectMember(Connection conn, String custId) throws SQLException;

	void insertMember(Connection conn, Member member) throws SQLException;

	void updateMember(Connection conn, Member member) throws SQLException;
}