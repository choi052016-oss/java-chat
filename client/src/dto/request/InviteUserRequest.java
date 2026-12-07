package dto.request;

import dto.type.DtoType;

public class InviteUserRequest extends DTO {
    private String roomName;
    private String targetUserId;

    public InviteUserRequest(String roomName, String targetUserId) {
        super(DtoType.INVITE_USER);
        this.roomName = roomName;
        this.targetUserId = targetUserId;
    }

    @Override
    public String toString() {
        // 서버가 "방이름,초대할ID" 로 쪼개서 읽습니다.
        return getType() + ":" + roomName + "," + targetUserId;
    }
}