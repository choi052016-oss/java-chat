package dto.request;

import dto.type.DtoType;

/**
 * [신규] 관리자가 서버에 "사용자 강퇴"를 요청하는 DTO
 */
public class KickUserRequest extends DTO {
    
    private String targetUserId; // 강퇴 대상 ID

    public KickUserRequest(String targetUserId) {
        super(DtoType.KICK_USER);
        this.targetUserId = targetUserId;
    }
    
    @Override
    public String toString() {
        // "KICK_USER:강퇴할ID" 형식으로 전송
        return super.toString() + this.targetUserId; 
    }
}