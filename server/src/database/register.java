package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException; // SQLException 임포트 필수
import java.util.ArrayList;
import java.util.Base64; 
import java.util.List;
import domain.User;
import domain.ProfileInfo;

public class register {

    private static final String DB_URL = System.getenv().getOrDefault("CHAT_DB_URL", "jdbc:oracle:thin:@localhost:1522/xe");
    private static final String DB_USER = System.getenv("CHAT_DB_USER");
    private static final String DB_PASS = System.getenv("CHAT_DB_PASSWORD");

    /**
     * [수정됨] 회원가입 기능 (Unique 제약조건 오류 방지 로직 추가)
     */
    public boolean registerUser(String id, String password, String nickname, String name, String sex, String birthday, String phoneNumber, String address, String profile_image_path, String role, String profile_image_base64) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        // 1단계: 텍스트 정보 먼저 저장 (이미지는 EMPTY_BLOB)
        String sql = "INSERT INTO PROFILE "
                   + "(\"ID\", \"PASSWORD\", \"NICKNAME\", \"NAME\", \"SEX\", \"BIRTHDAY\", \"PHONENUMBER\", \"ADDRESS\", \"PROFILE_IMAGE_PATH\", \"ROLE\", \"PROFILE_IMAGE\") "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, EMPTY_BLOB())";

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, id);
            pstmt.setString(2, password);
            pstmt.setString(3, nickname);
            pstmt.setString(4, name);
            pstmt.setString(5, sex);
            pstmt.setString(6, birthday);
            pstmt.setString(7, phoneNumber);
            pstmt.setString(8, address);
            pstmt.setString(9, profile_image_path);
            
            // role이 없으면 기본값 'USER'
            if (role == null || role.isEmpty() || role.equals("null")) {
                pstmt.setString(10, "USER");
            } else {
                pstmt.setString(10, role);
            }

            int result = pstmt.executeUpdate();
            
            // 2단계: 회원가입이 성공했고, 이미지 데이터가 있다면 즉시 업데이트
            if (result > 0) {
                // profile_image_base64 변수에 실제 이미지 데이터(Base64 문자열)가 들어있어야 합니다.
                if (profile_image_base64 != null && !profile_image_base64.equals("null") && !profile_image_base64.isEmpty()) {
                    try {
                        byte[] imageBytes = Base64.getDecoder().decode(profile_image_base64);
                        // ★ [오류 해결] 같은 클래스에 정의된 updateProfileImage 호출
                        updateProfileImage(id, imageBytes); 
                        System.out.println("[DB] 가입 시 프로필 사진 저장 완료");
                    } catch (IllegalArgumentException e) {
                        System.out.println("[DB] 이미지 데이터 형식이 잘못되었습니다.");
                    }
                }
                return true;
            }
            return false;

        } catch (java.sql.SQLException e) {
            // ★ [핵심] ORA-00001: Unique Constraint 에러 코드를 잡아내고 서버 튕김 방지
            if (e.getErrorCode() == 1) { 
                System.err.println("[DB ERROR] 가입 실패: ID 또는 닉네임이 이미 존재합니다.");
                return false; 
            }
            System.err.println("[DB ERROR] 알 수 없는 SQL 오류 발생:");
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("[DB ERROR] 회원가입 중 일반 오류 발생:");
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // --- [오류 해결] 누락되었던 updateProfileImage 메서드 (Class 내부에 추가) ---
    
    /**
     * [중요] 프로필 사진 업데이트 (로비 및 회원가입 시 사용)
     * 이 메서드가 없어서 registerUser에서 컴파일 오류가 났습니다.
     */
    public boolean updateProfileImage(String userId, byte[] imageBytes) {
        String sql = "UPDATE PROFILE SET \"PROFILE_IMAGE\" = ? WHERE \"ID\" = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            if (conn == null) return false;
            pstmt = conn.prepareStatement(sql);
            if (imageBytes != null) {
                pstmt.setBytes(1, imageBytes);
            } else {
                pstmt.setNull(1, java.sql.Types.BLOB);
            }
            pstmt.setString(2, userId);
            int count = pstmt.executeUpdate();
            return count > 0;
        } catch (Exception e) {
            System.err.println("[DB ERROR] 프로필 이미지 저장 실패:");
            e.printStackTrace();
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
    
    // --- [기존] 나머지 메서드들 (생략) ---
    
    public boolean isIdExists(String id) {
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try { Class.forName("oracle.jdbc.driver.OracleDriver"); conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS); String sql = "SELECT \"ID\" FROM PROFILE WHERE \"ID\" = ?"; pstmt = conn.prepareStatement(sql); pstmt.setString(1, id); rs = pstmt.executeQuery(); return rs.next(); } catch (Exception e) { e.printStackTrace(); return true; } finally { try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }}
    }
    
    public boolean isNicknameExists(String nickname) {
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try { Class.forName("oracle.jdbc.driver.OracleDriver"); conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS); String sql = "SELECT \"NICKNAME\" FROM PROFILE WHERE \"NICKNAME\" = ?"; pstmt = conn.prepareStatement(sql); pstmt.setString(1, nickname); rs = pstmt.executeQuery(); return rs.next(); } catch (Exception e) { e.printStackTrace(); return true; } finally { try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }}
    }

    public User loginUser(String id, String password) {
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            String sql = "SELECT \"ID\", \"NICKNAME\", \"PASSWORD\", \"ROLE\", \"PROFILE_IMAGE\" FROM PROFILE WHERE \"ID\" = ? AND \"PASSWORD\" = ?";
            pstmt = conn.prepareStatement(sql); pstmt.setString(1, id); pstmt.setString(2, password); rs = pstmt.executeQuery();
            if (rs.next()) return new User(rs.getString("ID"), rs.getString("NICKNAME"), rs.getString("PASSWORD"), rs.getString("ROLE"), rs.getBytes("PROFILE_IMAGE"));
            else return null;
        } catch (Exception e) { e.printStackTrace(); return null; } finally { try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }}
    }

    public List<ProfileInfo> getAllProfiles() {
        List<ProfileInfo> profiles = new ArrayList<>();
        String sql = "SELECT \"ID\", \"PASSWORD\", \"NICKNAME\", \"NAME\", \"SEX\", \"BIRTHDAY\", \"PHONENUMBER\", \"ADDRESS\", \"PROFILE_IMAGE_PATH\", \"PROFILE_IMAGE\", \"ROLE\" FROM PROFILE ORDER BY \"ID\" ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) profiles.add(mapResultSetToProfileInfo(rs));
        } catch (Exception e) { e.printStackTrace(); } return profiles;
    }

    public List<ProfileInfo> searchProfiles(String searchTerm) {
        List<ProfileInfo> profiles = new ArrayList<>();
        String sql = "SELECT \"ID\", \"PASSWORD\", \"NICKNAME\", \"NAME\", \"SEX\", \"BIRTHDAY\", \"PHONENUMBER\", \"ADDRESS\", \"PROFILE_IMAGE_PATH\", \"PROFILE_IMAGE\", \"ROLE\" FROM PROFILE WHERE \"ID\" LIKE ? OR \"NICKNAME\" LIKE ? ORDER BY \"ID\" ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchTerm + "%"); pstmt.setString(2, "%" + searchTerm + "%");
            try (ResultSet rs = pstmt.executeQuery()) { while (rs.next()) profiles.add(mapResultSetToProfileInfo(rs)); }
        } catch (Exception e) { e.printStackTrace(); } return profiles;
    }

    private ProfileInfo mapResultSetToProfileInfo(ResultSet rs) throws SQLException {
        return new ProfileInfo(rs.getString("ID"), rs.getString("PASSWORD"), rs.getString("NICKNAME"), rs.getString("NAME"), rs.getString("SEX"), rs.getString("BIRTHDAY"), rs.getString("PHONENUMBER"), rs.getString("ADDRESS"), rs.getString("PROFILE_IMAGE_PATH"), rs.getBytes("PROFILE_IMAGE"), rs.getString("ROLE"));
    }

    public void banUser(String userId) {
        String deleteSql = "DELETE FROM BANNED_USERS WHERE user_id = ?";
        String insertSql = "INSERT INTO BANNED_USERS (user_id, banned_until) VALUES (?, SYSTIMESTAMP + INTERVAL '5' MINUTE)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) { pstmt.setString(1, userId); pstmt.executeUpdate(); }
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) { pstmt.setString(1, userId); pstmt.executeUpdate(); System.out.println("⛔ " + userId + " 님을 5분간 차단했습니다."); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public long isBanned(String userId) {
        String sql = "SELECT extract(day from diff)*24*60*60 + extract(hour from diff)*60*60 + extract(minute from diff)*60 + extract(second from diff) as remain_seconds FROM (SELECT banned_until - SYSTIMESTAMP as diff FROM BANNED_USERS WHERE user_id = ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) { if (rs.next()) { double seconds = rs.getDouble("remain_seconds"); if (seconds > 0) return (long) seconds; } }
            try (PreparedStatement delPstmt = conn.prepareStatement("DELETE FROM BANNED_USERS WHERE user_id = ?")) { delPstmt.setString(1, userId); delPstmt.executeUpdate(); }
        } catch (Exception e) { e.printStackTrace(); } return 0;
    }

    public boolean updatePassword(String userId, String currentPassword, String newPassword) {
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            String checkSql = "SELECT \"PASSWORD\" FROM PROFILE WHERE \"ID\" = ?";
            pstmt = conn.prepareStatement(checkSql); pstmt.setString(1, userId); rs = pstmt.executeQuery();
            if (rs.next()) {
                if (!rs.getString("PASSWORD").equals(currentPassword)) { System.out.println("비번 불일치"); return false; }
            } else return false;
            pstmt.close();
            String updateSql = "UPDATE PROFILE SET \"PASSWORD\" = ? WHERE \"ID\" = ?";
            pstmt = conn.prepareStatement(updateSql); pstmt.setString(1, newPassword); pstmt.setString(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; } finally { try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {} }
    }

    public boolean updateId(String currentId, String password, String newId) {
        Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            String checkSql = "SELECT \"PASSWORD\" FROM PROFILE WHERE \"ID\" = ?";
            pstmt = conn.prepareStatement(checkSql); pstmt.setString(1, currentId); rs = pstmt.executeQuery();
            if (rs.next()) {
                if (!rs.getString("PASSWORD").equals(password)) { System.out.println("비번 불일치"); return false; }
            } else return false;
            pstmt.close();
            if (isIdExists(newId)) return false;
            String[] tables = {"PROFILE", "CHAT_ROOM_MEMBERS", "CHAT_ROOMS", "BANNED_USERS"};
            String[] cols = {"ID", "user_id", "creator_id", "user_id"};
            for(int i=0; i<tables.length; i++) {
                try {
                    String colName = cols[i]; if(tables[i].equals("PROFILE")) colName = "\"ID\"";
                    String updateSql = "UPDATE " + tables[i] + " SET " + colName + " = ? WHERE " + colName + " = ?";
                    PreparedStatement p = conn.prepareStatement(updateSql); p.setString(1, newId); p.setString(2, currentId); p.executeUpdate(); p.close();
                } catch(Exception ex) {}
            }
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; } finally { try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {} }
    }

    public String findIdByNameAndPhone(String name, String phone) {
        String sql = "SELECT \"ID\" FROM PROFILE WHERE \"NAME\" = ? AND \"PHONENUMBER\" = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("ID");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public String findPwByIdNamePhone(String id, String name, String phone) {
        String sql = "SELECT \"PASSWORD\" FROM PROFILE WHERE \"ID\" = ? AND \"NAME\" = ? AND \"PHONENUMBER\" = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, phone);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("PASSWORD");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}