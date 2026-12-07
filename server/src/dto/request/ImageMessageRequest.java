package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class ImageMessageRequest extends DTO {
    
    private String chatRoomName;
    private String senderId;
    private String base64Image; // 이미지 데이터

    // [1] 클라이언트용 생성자
    public ImageMessageRequest(String chatRoomName, String senderId, String base64Image) {
        super(DtoType.IMAGE_CHAT); // [수정] IMAGE_CHAT 사용
        this.chatRoomName = chatRoomName;
        this.senderId = senderId;
        this.base64Image = base64Image;
    }
    
    // [2] 서버 파싱용 생성자
    public ImageMessageRequest(String message) {
        super(DtoType.IMAGE_CHAT); // [수정] IMAGE_CHAT 사용
        // "방이름#유저ID#이미지데이터" (#으로 구분)
        String[] parts = message.split("#", 3);
        if (parts.length == 3) {
            this.chatRoomName = parts[0];
            this.senderId = parts[1];
            this.base64Image = parts[2];
        }
    }

    public String getChatRoomName() { return chatRoomName; }
    public String getSenderId() { return senderId; }
    public String getBase64Image() { return base64Image; }

    @Override
    public String toString() {
        return super.toString() + chatRoomName + "#" + senderId + "#" + base64Image;
    }
}