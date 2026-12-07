package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import domain.LogEntry;
import dto.type.MessageType;

public class LogDB {

    // [기존] 로그 저장
    public void addLog(String roomName, String userName, String message, MessageType type) {
        String sql = "INSERT INTO CHAT_LOGS (log_id, room_name, user_name, message, sent_at, message_type) " +
                     "VALUES (chat_logs_seq.NEXTVAL, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBManager.getConnection(); 
            if (conn == null) return;
            
            pstmt = conn.prepareStatement(sql); 
            pstmt.setString(1, roomName);
            pstmt.setString(2, userName);
            pstmt.setString(3, message); 
            pstmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            pstmt.setString(5, type.name()); 
            
            pstmt.executeUpdate(); 
        } catch (Exception e) {
            System.out.println("--- 채팅 로그 삽입 오류 ---");
            e.printStackTrace(); 
        } finally {
            try { if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // [기존] 특정 방의 로그 조회
    public List<LogEntry> getLogsByRoomName(String roomName) {
        List<LogEntry> logs = new ArrayList<>();
        String sql = "SELECT log_id, room_name, user_name, message, message_type, TO_CHAR(sent_at, 'YYYY-MM-DD HH24:MI:SS') as sent_time " + 
                     "FROM CHAT_LOGS WHERE room_name = ? ORDER BY log_id ASC";  
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try {
            conn = DBManager.getConnection();
            if (conn == null) return logs;
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, roomName); 
            rs = pstmt.executeQuery();
            while (rs.next()) {
                String typeStr = rs.getString("message_type");
                MessageType type = MessageType.CHAT;
                try { if (typeStr != null) type = MessageType.valueOf(typeStr); } catch (Exception e) {}

                logs.add(new LogEntry(
                    rs.getInt("log_id"), 
                    rs.getString("room_name"), 
                    rs.getString("user_name"), 
                    rs.getString("message"), 
                    rs.getString("sent_time"),
                    type 
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return logs; 
    }

    // [기존] 전체 로그 조회 (관리자용)
    public List<LogEntry> getAllLogs() {
        List<LogEntry> logs = new ArrayList<>();
        String sql = "SELECT log_id, room_name, user_name, message, message_type, TO_CHAR(sent_at, 'YYYY-MM-DD HH24:MI:SS') as sent_time " + 
                     "FROM CHAT_LOGS ORDER BY log_id DESC";
        Connection conn = null; Statement stmt = null; ResultSet rs = null;
        try {
            conn = DBManager.getConnection();
            if (conn == null) return logs;
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String typeStr = rs.getString("message_type");
                MessageType type = MessageType.CHAT;
                try { if (typeStr != null) type = MessageType.valueOf(typeStr); } catch (Exception e) {}

                logs.add(new LogEntry(
                    rs.getInt("log_id"), 
                    rs.getString("room_name"), 
                    rs.getString("user_name"), 
                    rs.getString("message"), 
                    rs.getString("sent_time"),
                    type
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return logs;
    }
    
    // [기존] 로그 삭제
    public boolean deleteLog(int logId) {
        String sql = "DELETE FROM CHAT_LOGS WHERE log_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBManager.getConnection();
            if (conn == null) return false;
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, logId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // ★ [추가됨] 채팅 내용 검색 기능 (모든 유저용)
    // 방 이름과 검색어(keyword)를 받아서 일치하는 로그만 반환합니다.
    public List<LogEntry> searchLogs(String roomName, String keyword) {
        List<LogEntry> list = new ArrayList<>();
        
        // LIKE 연산자를 사용하여 부분 일치 검색 (앞뒤로 % 붙임)
        String sql = "SELECT log_id, room_name, user_name, message, message_type, TO_CHAR(sent_at, 'YYYY-MM-DD HH24:MI:SS') as sent_time " +
                     "FROM CHAT_LOGS WHERE room_name = ? AND message LIKE ? ORDER BY log_id ASC";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, roomName);
            pstmt.setString(2, "%" + keyword + "%"); // 검색어 포함 (%)
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String typeStr = rs.getString("message_type");
                MessageType type = MessageType.CHAT;
                try { if (typeStr != null) type = MessageType.valueOf(typeStr); } catch (Exception e) {}

                // 검색 결과도 LogEntry 리스트로 반환
                list.add(new LogEntry(
                    rs.getInt("log_id"),
                    rs.getString("room_name"),
                    rs.getString("user_name"),
                    rs.getString("message"),
                    rs.getString("sent_time"),
                    type
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {}
        }
        return list;
    }
}