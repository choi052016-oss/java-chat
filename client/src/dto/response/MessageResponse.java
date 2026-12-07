package dto.response;

import dto.type.DtoType;
import dto.type.MessageType;
import dto.request.*;
public class MessageResponse extends DTO {
    private MessageType messageType;
    private String chatRoomName;
    private String userName;
    private String message;

    // 1. [서버용] 보낼 때 쓰는 생성자
    public MessageResponse(MessageType messageType, String chatRoomName, String userName, String message) {
        super(DtoType.MESSAGE);
        this.messageType = messageType;
        this.chatRoomName = chatRoomName;
        this.userName = userName;
        this.message = message;
    }

    // 2. [클라이언트용] 받을 때 쓰는 생성자 (★ 여기가 에러난 곳)
    public MessageResponse(String msg) {
        super(DtoType.MESSAGE);
        
        // 포맷: "타입,방이름,보낸사람,내용" (총 4개)
        // limit을 4로 설정해서 빈 내용이라도 배열 크기를 확보
        String[] parts = msg.split(",", 4);
        
        try {
            // 1번째: 메시지 타입 (CHAT, ENTER, EXIT 등)
            if (parts.length >= 1) {
                this.messageType = MessageType.valueOf(parts[0]);
            } else {
                this.messageType = MessageType.CHAT; // 기본값
            }

            // 2번째: 방 이름
            if (parts.length >= 2) {
                this.chatRoomName = parts[1];
            } else {
                this.chatRoomName = "Unknown";
            }

            // 3번째: 보낸 사람
            if (parts.length >= 3) {
                this.userName = parts[2];
            } else {
                this.userName = "Unknown";
            }

            // 4번째: 내용 (여기가 없어서 에러났음)
            if (parts.length >= 4) {
                this.message = parts[3];
            } else {
                this.message = ""; // 내용이 없으면 빈 문자열 처리
            }
            
        } catch (Exception e) {
            // 파싱 중 에러나면 기본값 설정해서 튕김 방지
            this.messageType = MessageType.CHAT;
            this.chatRoomName = "Error";
            this.userName = "System";
            this.message = msg; 
        }
    }

    @Override
    public String toString() {
        // 보낼 때: "MESSAGE:타입,방이름,보낸사람,내용"
        return getType() + ":" + messageType + "," + chatRoomName + "," + userName + "," + message;
    }

    // Getter
    public MessageType getMessageType() { return messageType; }
    public String getChatRoomName() { return chatRoomName; }
    public String getUserName() { return userName; }
    public String getMessage() { return message; }
}