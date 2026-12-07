package dto.request;

import dto.type.DtoType;

public class GetChatRoomUsersRequest extends DTO {
    
    private String chatRoomName;

    public GetChatRoomUsersRequest(String chatRoomName) {
        super(DtoType.GET_CHAT_ROOM_USERS);
        this.chatRoomName = chatRoomName;
    }

    public String getChatRoomName() {
        return chatRoomName;
    }

    @Override
    public String toString() {
        return super.toString() + chatRoomName;
    }
}