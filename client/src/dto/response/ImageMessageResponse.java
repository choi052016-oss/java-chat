package dto.response;

import dto.request.DTO;
import dto.type.DtoType;

public class ImageMessageResponse extends DTO {
    private String chatRoomName;
    private String senderId;
    private String base64Image;

    public ImageMessageResponse(String chatRoomName, String senderId, String base64Image) {
        super(DtoType.IMAGE_CHAT); // [수정] IMAGE_CHAT 사용
        this.chatRoomName = chatRoomName;
        this.senderId = senderId;
        this.base64Image = base64Image;
    }

    public ImageMessageResponse(String message) {
        super(DtoType.IMAGE_CHAT); // [수정] IMAGE_CHAT 사용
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