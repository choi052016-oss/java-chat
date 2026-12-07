package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet; // [추가] 중복 제거용
import java.util.List;
import java.util.Set;     // [추가] 중복 제거용
import domain.ChatRoom;
import domain.User;

public class ChatRoomDB {

    // 1. 방 생성
    public void createChatRoom(String roomName, String ownerId, boolean isAnonymous, String region, String category, int roomType) {
        String sql = "INSERT INTO CHAT_ROOMS (room_id, room_name, owner_id, is_anonymous, region, category, created_at, room_type) " +
                     "VALUES (chat_rooms_seq.NEXTVAL, ?, ?, ?, ?, ?, SYSDATE, ?)";
        
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, roomName);
            pstmt.setString(2, ownerId);
            pstmt.setString(3, String.valueOf(isAnonymous)); 
            pstmt.setString(4, region);
            pstmt.setString(5, category);
            pstmt.setString(6, String.valueOf(roomType)); 
            pstmt.executeUpdate();
            
        } catch (Exception e) { 
            e.printStackTrace(); 
        } finally {
            try { if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        
        // 방장을 멤버로 추가
        addMember(roomName, ownerId);
    }
    
    public void createChatRoom(String roomName, String ownerId, boolean isAnonymous, String region, String category) {
        createChatRoom(roomName, ownerId, isAnonymous, region, category, 0);
    }

    // 2. 채팅방 목록 로드
    public List<ChatRoom> loadAllChatRooms() {
        List<ChatRoom> list = new ArrayList<>();
        
        // 로비 목록은 BLOB이 없으므로 COUNT(DISTINCT ...) 사용 가능 (안전함)
        String sql = "SELECT r.room_name, r.is_anonymous, r.region, r.category, r.room_type, " +
                     "(SELECT COUNT(DISTINCT m.user_id) FROM CHAT_ROOM_MEMBERS m WHERE m.room_name = r.room_name) as member_count " +
                     "FROM CHAT_ROOMS r ORDER BY r.created_at DESC";
        
        try (Connection conn = DBManager.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql); 
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                boolean isAnon = Boolean.parseBoolean(rs.getString("is_anonymous"));
                int rType = 0;
                try { rType = Integer.parseInt(rs.getString("room_type")); } catch (Exception e) {}

                ChatRoom room = new ChatRoom(
                    rs.getString("room_name"), 
                    isAnon,
                    rs.getString("region"), 
                    rs.getString("category"), 
                    rType
                );
                room.setUserCount(rs.getInt("member_count"));
                list.add(room);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    
    public String findPrivateChatRoom(String user1, String user2) {
        String r1 = "Private_" + user1 + "_" + user2;
        String r2 = "Private_" + user2 + "_" + user1;
        String sql = "SELECT room_name FROM CHAT_ROOMS WHERE room_name = ? OR room_name = ?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r1); pstmt.setString(2, r2);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("room_name");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // 3. 멤버 추가
    public void addMember(String roomName, String userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBManager.getConnection();
            // 중복 체크
            String checkSql = "SELECT id FROM CHAT_ROOM_MEMBERS WHERE room_name = ? AND user_id = ?";
            pstmt = conn.prepareStatement(checkSql);
            pstmt.setString(1, roomName);
            pstmt.setString(2, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) return; // 이미 있으면 종료
            
            rs.close();
            pstmt.close();

            // 추가
            String insertSql = "INSERT INTO CHAT_ROOM_MEMBERS (room_name, user_id, joined_at) VALUES (?, ?, SYSDATE)";
            pstmt = conn.prepareStatement(insertSql);
            pstmt.setString(1, roomName);
            pstmt.setString(2, userId);
            pstmt.executeUpdate();
            
        } catch (Exception e) { 
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
    
    public void removeMember(String roomName, String userId) {
        String sql = "DELETE FROM CHAT_ROOM_MEMBERS WHERE room_name = ? AND user_id = ?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomName);
            pstmt.setString(2, userId);
            pstmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    
 // [참고] ChatRoomDB.java 에도 이게 있어야 함
    public boolean deleteChatRoom(String roomName) {
        String sql = "DELETE FROM CHAT_ROOMS WHERE room_name = ?";
        try (Connection conn = DBManager.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomName);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }
    
    public List<User> getMembers(String roomName) {
        List<User> list = new ArrayList<>();
        Set<String> addedUserIds = new HashSet<>(); // 중복 방지용 Set
        
        // SQL에서 DISTINCT 제거 (BLOB 에러 방지)
        String sql = "SELECT p.\"ID\", p.\"NICKNAME\", p.\"ROLE\", p.\"PROFILE_IMAGE\" " +
                     "FROM PROFILE p " +
                     "JOIN CHAT_ROOM_MEMBERS c ON p.\"ID\" = c.user_id " +
                     "WHERE c.room_name = ?";
        
        try (Connection conn = DBManager.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, roomName);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String userId = rs.getString("ID");
                
                // [핵심] 자바 코드에서 중복 ID 걸러내기
                if (addedUserIds.contains(userId)) {
                    continue; // 이미 리스트에 담은 사람이면 건너뜀
                }
                addedUserIds.add(userId);

                // 리스트에 추가
                list.add(new User(
                    userId,
                    rs.getString("NICKNAME"),
                    null,
                    rs.getString("ROLE"),
                    rs.getBytes("PROFILE_IMAGE")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}