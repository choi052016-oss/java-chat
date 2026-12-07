package dto.response;

import domain.ChatRoom;
import domain.User;
import dto.type.DtoType;
import dto.request.DTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Base64;

public class InitResponse extends DTO {

    private List<ChatRoom> chatRooms = new ArrayList<>();
    private List<User> users = new ArrayList<>();
    private User me; 

    // [1] 서버용 생성자 (서버와 코드를 공유한다면 필요, 아니면 생략 가능)
    public InitResponse(List<ChatRoom> chatRooms, List<User> users, User me) {
        super(DtoType.INIT); 
        this.chatRooms = chatRooms;
        this.users = users;
        this.me = me; 
    }
    
    // [2] ★ 클라이언트용 생성자 (이 부분이 핵심입니다)
    public InitResponse(String message) {
        super(DtoType.INIT);
        
        // 구조: "방목록+유저목록+내정보"
        String[] parts = message.split("\\+", 3);
        
        // 1. 채팅방 목록 파싱
        if (parts.length >= 1 && !parts[0].isEmpty()) {
            String[] rooms = parts[0].split("\\|");
            for (String r : rooms) {
                try {
                    // ★ [수정됨] 서버가 보내준 6가지 정보를 순서대로 자릅니다.
                    // 순서: 이름(0), 익명(1), 인원수(2), 지역(3), 카테고리(4), 타입(5)
                    String[] rParts = r.split(",", 6);
                    
                    if (rParts.length >= 6) {
                        String rName = rParts[0];
                        boolean isAnon = "true".equals(rParts[1]) || "1".equals(rParts[1]);
                        
                        // 여기가 핵심: 2번째 인덱스가 '인원수'입니다.
                        int count = Integer.parseInt(rParts[2]); 
                        
                        String region = rParts[3];
                        String category = rParts[4];
                        int roomType = Integer.parseInt(rParts[5]);
                        
                        // ChatRoom 객체 생성
                        ChatRoom room = new ChatRoom(rName, isAnon, region, category, roomType);
                        
                        // 인원수 세팅 (이게 되어야 로비에 숫자가 뜹니다)
                        room.setUserCount(count); 
                        
                        this.chatRooms.add(room);
                    }
                } catch (Exception e) {
                    System.out.println("[InitResponse] 방 파싱 에러: " + r);
                }
            }
        }

        // 2. 사용자 목록 파싱
        if (parts.length >= 2 && !parts[1].isEmpty()) {
            String[] userStrings = parts[1].split("\\|");
            for (String uStr : userStrings) {
                try {
                    String[] uParts = uStr.split(",");
                    if (uParts.length >= 2) {
                        User u = new User(uParts[0], uParts[1]);
                        // 온라인 상태 파싱
                        if (uParts.length >= 3) {
                            u.setOnline("1".equals(uParts[2]) || "true".equals(uParts[2]));
                        }
                        this.users.add(u); 
                    }
                } catch (Exception e) {}
            }
        }
        
        // 3. 내 정보 파싱
        if (parts.length == 3 && !parts[2].isEmpty()) {
            String[] meData = parts[2].split(",", 4); 
            if (meData.length >= 3) {
                String id = meData[0];
                String name = meData[1];
                String role = meData[2];
                byte[] imageBytes = null;
                // 이미지 데이터가 있고 "null" 문자열이 아니면 디코딩
                if (meData.length == 4 && !"null".equals(meData[3])) {
                    try { imageBytes = Base64.getDecoder().decode(meData[3]); } catch (Exception e) {}
                }
                this.me = new User(id, name); 
                this.me.setRole(role);
                this.me.setProfileImage(imageBytes); 
                this.me.setOnline(true); 
            }
        }
    }
    
    public List<ChatRoom> getChatRooms() { return chatRooms; }
    public List<User> getUsers() { return users; }
    public User getMe() { return me; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getType().name()).append(":"); 

        // 1. 채팅방
        if (chatRooms != null && !chatRooms.isEmpty()) {
            for (int i = 0; i < chatRooms.size(); i++) {
                ChatRoom r = chatRooms.get(i);
                // ChatRoom.toString()이 "이름,익명,인원수,지역,카테고리,타입" 형태로 반환되어야 함
                sb.append(r.toString());
                if (i < chatRooms.size() - 1) sb.append("|");
            }
        }
        sb.append("+");

        // 2. 유저
        if (users != null && !users.isEmpty()) {
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                sb.append(u.getId()).append(",").append(u.getName()).append(",").append(u.isOnline() ? "1" : "0");
                if (i < users.size() - 1) sb.append("|");
            }
        }
        sb.append("+");
        
        // 3. 나
        if (me != null) {
            String encodedImage = "null";
            if (me.getProfileImage() != null) {
                try { encodedImage = Base64.getEncoder().encodeToString(me.getProfileImage()); } catch (Exception e) {}
            }
            sb.append(me.getId()).append(",").append(me.getName()).append(",").append(me.getRole()).append(",").append(encodedImage);
        }
        return sb.toString();
    }
}