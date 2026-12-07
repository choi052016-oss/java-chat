package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class RequestPrivateChat extends DTO {
    private String requesterId; // 요청자
    private String targetId;    // 상대방

    // [클라이언트용 생성자]
    public RequestPrivateChat(String requesterId, String targetId) {
        super(DtoType.REQ_PRIVATE_CHAT);
        this.requesterId = requesterId;
        this.targetId = targetId;
    }

    // [서버용 생성자]
    public RequestPrivateChat(String message) {
        super(DtoType.REQ_PRIVATE_CHAT);
        if (message != null) {
            String[] tokens = message.split(",");
            if (tokens.length >= 2) {
                this.requesterId = tokens[0];
                this.targetId = tokens[1];
            }
        }
    }

    public String getRequesterId() { return requesterId; }
    public String getTargetId() { return targetId; }

    // [★★★핵심★★★] 이 부분이 없으면 서버로 데이터가 안 갑니다!
    @Override
    public String toString() {
        return getType() + ":" + requesterId + "," + targetId;
    }
}