package dto.response;

import domain.ChatRoom;
import dto.response.DTO;
import dto.type.DtoType;

public class CreateChatRoomResponse extends DTO {

    private ChatRoom chatRoom;
    private String userId;
    private boolean isAnonymous; // [추가]

    // [1] 서버용 생성자
    public CreateChatRoomResponse(ChatRoom chatRoom, String userId) {
        super(DtoType.CREATE_CHAT);
        this.chatRoom = chatRoom;
        this.userId = userId;
        this.isAnonymous = chatRoom.isAnonymous(); // [추가] 객체에서 가져옴
    }
    
    // [2] 클라이언트용 생성자 (파싱)
    public CreateChatRoomResponse(String message) {
        super(DtoType.CREATE_CHAT);
        // "방이름,ID,익명여부"
        String[] parts = message.split(",", 3);
        
        if (parts.length >= 2) {
            this.name = parts[0]; // (임시 필드 name 사용)
            this.userId = parts[1];
            
            // 3번째 데이터가 있으면 익명 여부 파싱
            if (parts.length == 3) {
                this.isAnonymous = Boolean.parseBoolean(parts[2]);
            }
        }
    }
    
    // (클라이언트에서 사용하기 위한 임시 필드 및 Getter)
    private String name;
    public String getName() { return (chatRoom != null) ? chatRoom.getName() : name; }
    
    public String getUserId() { return userId; }
    public boolean isAnonymous() { return isAnonymous; }

    @Override
    public String toString() {
        // 전송 형식: "방이름,ID,익명여부"
        String rName = (chatRoom != null) ? chatRoom.getName() : name;
        return super.toString() + rName + "," + userId + "," + isAnonymous;
    }
}