package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.logging.Logger;
import java.util.logging.Level;

public class AdminDAO {

    private static final String DB_URL = System.getenv().getOrDefault("CHAT_DB_URL", "jdbc:oracle:thin:@localhost:1522/xe");
    private static final String DB_USER = System.getenv("CHAT_DB_USER");
    private static final String DB_PASS = System.getenv("CHAT_DB_PASSWORD");
    private static final Logger logger = Logger.getLogger(AdminDAO.class.getName());

    /**
     * 관리자: 유저 강제 차단 (5분간 접속 차단)
     */
    public void banUser(String userId) {
        String deleteSql = "DELETE FROM BANNED_USERS WHERE USER_ID = ?";
        // BANNED_UNTIL 컬럼과 SYSTIMESTAMP + INTERVAL 사용 (이전 논의된 호환 SQL)
        String insertSql = "INSERT INTO BANNED_USERS (USER_ID, BANNED_UNTIL) VALUES (?, SYSTIMESTAMP + INTERVAL '5' MINUTE)";
        
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            conn.setAutoCommit(false); 

            // 1. 기존 차단 기록 삭제
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) { 
                pstmt.setString(1, userId); 
                pstmt.executeUpdate(); 
            }
            // 2. 새로운 차단 기록 삽입
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) { 
                pstmt.setString(1, userId); 
                pstmt.executeUpdate(); 
                logger.info("⛔ " + userId + " 님을 5분간 차단했습니다."); 
            }
            conn.commit(); 
        } catch (java.sql.SQLException e) { 
            if (conn != null) try { conn.rollback(); } catch (SQLException rollbackEx) {}
            logger.log(Level.SEVERE, "Ban application failed.", e); 
        } catch (Exception e) { 
            logger.log(Level.SEVERE, "Unexpected error in banUser.", e); 
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    /**
     * 유저 로그인 시 차단 상태 확인 (남은 시간 반환)
     */
    public long isBanned(String userId) {
        // 남은 초 계산 (BANNED_UNTIL - SYSTIMESTAMP)
        String sql = "SELECT extract(day from diff)*24*60*60 + extract(hour from diff)*60*60 + extract(minute from diff)*60 + extract(second from diff) as remain_seconds FROM (SELECT BANNED_UNTIL - SYSTIMESTAMP as diff FROM BANNED_USERS WHERE USER_ID = ?)";
        
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            conn.setAutoCommit(false); 
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) { 
                long seconds = rs.getLong("remain_seconds"); 
                if (seconds > 0) return seconds; // 차단 시간 남음
            }
            
            // 차단 시간이 끝났거나 없으므로 DB에서 삭제 및 커밋
            try (PreparedStatement delPstmt = conn.prepareStatement("DELETE FROM BANNED_USERS WHERE USER_ID = ?")) { 
                delPstmt.setString(1, userId); 
                delPstmt.executeUpdate(); 
            }
            conn.commit(); 
            
        } catch (Exception e) { 
            if (conn != null) try { conn.rollback(); } catch (SQLException rollbackEx) {}
            logger.log(Level.SEVERE, "Ban check failed.", e); 
        } finally {
            try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return 0;
    }
}