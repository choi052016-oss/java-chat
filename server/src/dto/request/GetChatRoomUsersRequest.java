package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class GetChatRoomUsersRequest extends DTO {
    
    private String chatRoomName;

    // (클라이언트가 보내는 생성자)
    public GetChatRoomUsersRequest(String chatRoomName) {
        super(DtoType.GET_CHAT_ROOM_USERS);
        this.chatRoomName = chatRoomName;
    }

    // (서버가 문자열을 받아 파싱하는 생성자 - 필요한 경우 사용)
    public GetChatRoomUsersRequest(String message, boolean isServerParsing) {
         super(DtoType.GET_CHAT_ROOM_USERS);
         this.chatRoomName = message;
    }

    public String getChatRoomName() {
        return chatRoomName;
    }

    @Override
    public String toString() {
        // "GET_CHAT_ROOM_USERS:방이름"
        return super.toString() + chatRoomName;
    }
}