package dto.response;

import domain.ChatRoom;
import dto.request.DTO;
import dto.type.DtoType;

public class CreateChatRoomResponse extends DTO {
    
    private String name;
    private String userId;
    
    // [추가] 새로 생긴 필드들
    private boolean isAnonymous;
    private String region;
    private String category;
    private int roomType;

    // 1. [클라이언트용] 서버가 보낸 문자열을 해석(파싱)하는 생성자
    public CreateChatRoomResponse(String message) {
        super(DtoType.CREATE_CHAT);
        
        // 데이터 형식: "방이름|유저ID|익명여부(0/1)|지역|카테고리|방타입"
        String[] parts = message.split("\\|");
        
        // 최소한 이름과 유저ID는 있어야 함
        if (parts.length >= 2) {
            this.name = parts[0];
            this.userId = parts[1];
            
            // 추가 정보가 있으면 파싱, 없으면 기본값
            if (parts.length >= 6) {
                this.isAnonymous = "1".equals(parts[2]);
                this.region = parts[3];
                this.category = parts[4];
                try {
                    this.roomType = Integer.parseInt(parts[5]);
                } catch (NumberFormatException e) {
                    this.roomType = 0;
                }
            } else {
                // 구버전 데이터 호환용 기본값
                this.isAnonymous = false;
                this.region = "전체";
                this.category = "기타";
                this.roomType = 0;
            }
        }
    }

    // 2. [서버용] 객체를 문자열로 만들어서 보낼 때 쓰는 생성자
    public CreateChatRoomResponse(ChatRoom chatRoom, String userId) {
        super(DtoType.CREATE_CHAT);
        this.name = chatRoom.getName();
        this.userId = userId;
        this.isAnonymous = chatRoom.isAnonymous();
        this.region = chatRoom.getRegion();
        this.category = chatRoom.getCategory();
        this.roomType = chatRoom.getRoomType();
    }

    // 3. [전송용] toString 오버라이드 (서버 -> 클라이언트 전송 포맷 정의)
    @Override
    public String toString() {
        // DtoType:방이름|유저ID|익명(0/1)|지역|카테고리|타입
        return getType() + ":" + 
               name + "|" + 
               userId + "|" + 
               (isAnonymous ? "1" : "0") + "|" + 
               region + "|" + 
               category + "|" + 
               roomType;
    }

    // --- Getter 메서드들 (이게 있어야 MessageReceiver에서 오류가 안 남) ---
    
    public String getName() { return name; }
    public String getUserId() { return userId; }
    
    public boolean isAnonymous() { return isAnonymous; }
    public String getRegion() { return region; }
    public String getCategory() { return category; }
    public int getRoomType() { return roomType; }
}