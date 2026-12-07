package dto.response;

import domain.ChatRoom;
import dto.type.DtoType;
import java.util.List;

// [수정 1] implements DTO -> extends DTO (클래스 상속)
public class ChatRoomListResponse extends DTO {

    private List<ChatRoom> chatRooms;

    public ChatRoomListResponse(List<ChatRoom> chatRooms) {
        // [수정 2] 부모 클래스(DTO)의 생성자를 먼저 호출해줘야 함
        super(DtoType.CHAT_ROOM_LIST);
        this.chatRooms = chatRooms;
    }

    // getType()은 부모인 DTO 클래스에 이미 있으므로, 여기서 또 만들 필요가 없습니다. (삭제함)

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        // 부모 DTO가 가진 type을 가져옵니다.
        sb.append(getType().name()).append(":"); 
        
        if (chatRooms != null && !chatRooms.isEmpty()) {
            for (int i = 0; i < chatRooms.size(); i++) {
                ChatRoom room = chatRooms.get(i);
                
                // ChatRoom의 toString() 호출 (여기에 인원수가 포함됨)
                sb.append(room.toString());
                
                // 다음 방이 있으면 구분자(|) 추가
                if (i < chatRooms.size() - 1) {
                    sb.append("|");
                }
            }
        }
        return sb.toString();
    }
}