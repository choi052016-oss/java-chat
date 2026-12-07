package dto.request;

import dto.type.DtoType;

public class DeleteChatRoomRequest extends DTO {
    private String roomName;

    public DeleteChatRoomRequest(String roomName) {
        super(DtoType.DELETE_CHAT_ROOM);
        this.roomName = roomName;
    }

    public String getRoomName() { return roomName; }

    @Override
    public String toString() {
        return getType() + ":" + roomName;
    }
}