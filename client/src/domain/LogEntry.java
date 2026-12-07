package domain;

import dto.type.MessageType;

public class LogEntry {
    // 1. 필드 6개 정의
    private int id;             // 로그 ID (삭제시 필요)
    private String roomName;    // 방 이름
    private String userName;
    private String message;
    private String sentAt;
    private MessageType messageType;

    // 2. 생성자 (순서: ID, 방, 유저, 메시지, 시간, 타입)
    public LogEntry(int id, String roomName, String userName, String message, String sentAt, MessageType messageType) {
        this.id = id;
        this.roomName = roomName;
        this.userName = userName;
        this.message = message;
        this.sentAt = sentAt;
        this.messageType = messageType;
    }

    // 3. Getter 메서드들
    public int getLogId() { return id; }      // AdminFrame에서 getLogId()로 호출함
    public String getRoomName() { return roomName; }
    public String getUserName() { return userName; }
    public String getMessage() { return message; }
    public String getSentAt() { return sentAt; }
    public MessageType getMessageType() { return messageType; }
}