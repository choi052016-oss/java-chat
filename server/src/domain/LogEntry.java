package domain;

import dto.type.MessageType; // [필수] MessageType이 있는 패키지 임포트

// (이 클래스는 서버 -> 클라이언트로 전송될 수 있으므로,
// 클라이언트의 domain 패키지와 필드 구성이 일치해야 합니다.)

public class LogEntry {
    
    // DB의 CHAT_LOGS 테이블 컬럼과 일치
    private int logId;
    private String roomName;
    private String userName;
    private String message;
    private String sentAt; // (Timestamp를 String으로 변환)
    
    // [추가] 메시지 타입 필드 (CHAT / IMAGE 등)
    private MessageType messageType; 

    // [수정] 생성자: messageType 파라미터 추가
    public LogEntry(int logId, String roomName, String userName, String message, String sentAt, MessageType messageType) {
        this.logId = logId;
        this.roomName = roomName;
        this.userName = userName;
        this.message = message;
        this.sentAt = sentAt;
        this.messageType = messageType;
    }

    // (Getter 메서드들)
    public int getLogId() {
        return logId;
    }
    public String getRoomName() {
        return roomName;
    }
    public String getUserName() {
        return userName;
    }
    public String getMessage() {
        return message;
    }
    public String getSentAt() {
        return sentAt;
    }
    // [추가] Getter
    public MessageType getMessageType() {
        return messageType;
    }

    // (toString()은 디버깅이나 파싱용)
    @Override
    public String toString() {
        // [수정] 타입 정보도 문자열에 포함 (필요시)
        return logId + "|" + roomName + "|" + userName + "|" + sentAt + "|" + messageType + "|" + message;
    }
}