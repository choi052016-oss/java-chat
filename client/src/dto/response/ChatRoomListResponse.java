package dto.response;

import domain.ChatRoom;
import dto.type.DtoType;
import java.util.ArrayList;
import java.util.List;
import dto.request.*;

public class ChatRoomListResponse extends DTO {
    
    private List<ChatRoom> chatRooms = new ArrayList<>();

    // [핵심] 서버가 보낸 문자열(message)을 받아서 List<ChatRoom>으로 변환
    public ChatRoomListResponse(String message) {
        super(DtoType.CHAT_ROOM_LIST);
        
        // message 예시: "방1,0,1,서울,기타,0|방2,1,5,경기,친목,0"
        if (message == null || message.trim().isEmpty()) {
            return;
        }

        // 1. 파이프(|)로 각 방을 나눔
        String[] rooms = message.split("\\|");
        
        for (String r : rooms) {
            try {
                // 2. 쉼표(,)로 방 정보를 나눔 (총 6개 데이터)
                // 순서: 이름(0), 익명(1), 인원수(2), 지역(3), 카테고리(4), 타입(5)
                String[] parts = r.split(",", 6);
                
                if (parts.length >= 6) {
                    String name = parts[0];
                    boolean isAnonymous = "true".equals(parts[1]) || "1".equals(parts[1]);
                    int userCount = Integer.parseInt(parts[2]); // ★ 여기서 인원수 파싱
                    String region = parts[3];
                    String category = parts[4];
                    int roomType = Integer.parseInt(parts[5]); // ★ 여기서 방 타입 파싱

                    // 3. ChatRoom 객체 생성
                    ChatRoom room = new ChatRoom(name, isAnonymous, region, category, roomType);
                    
                    // ★ 중요: 파싱한 인원수를 넣어줘야 로비에 '0명'이 아닌 숫자가 뜸
                    room.setUserCount(userCount);
                    
                    chatRooms.add(room);
                }
            } catch (Exception e) {
                System.out.println("[ChatRoomListResponse] 파싱 에러: " + r);
                // 에러난 방은 건너뛰고 계속 진행
            }
        }
    }

    public List<ChatRoom> getChatRooms() {
        return chatRooms;
    }
}