package dto.response;

import domain.LogEntry;
import dto.request.DTO;
import dto.type.DtoType;
import dto.type.MessageType;

import java.util.ArrayList;
import java.util.List;

public class PastLogsResponse extends DTO {

    private String roomName;
    private List<LogEntry> pastLogs = new ArrayList<>();

    public PastLogsResponse(String message) {
        super(DtoType.PAST_LOGS);
        
        System.out.println("★서버에서 받은 로그 데이터: " + message);
        
        // message 형식: "방이름+로그데이터"
        String[] parts = message.split("\\+", 2); 
        if (parts.length != 2) return; 

        this.roomName = parts[0];
        String logsData = parts[1];

        if (logsData.isEmpty()) return; 

        String[] logs = logsData.split("\\|");
        
        for (String log : logs) {
            // 시간,유저,타입,메시지 (최대 4조각)
            String[] logParts = log.split(",", 4); 
            
            if (logParts.length >= 3) {
                String sentAt = logParts[0];
                String userName = logParts[1];
                MessageType type = MessageType.CHAT;
                String msgContent = "";

                if (logParts.length == 4) {
                    // [신규] 타입 정보가 있는 경우
                    try { type = MessageType.valueOf(logParts[2]); } 
                    catch (Exception e) { type = MessageType.CHAT; }
                    msgContent = logParts[3];
                } else {
                    // [구버전] 타입 정보 없음 -> 내용이 메시지
                    msgContent = logParts[2];
                }

                // [★핵심 수정: 이미지 자동 감지]
                // 서버가 타입을 안 보내줬더라도, 메시지 길이가 100자 넘고 공백이 없으면 이미지로 간주!
                if (type == MessageType.CHAT && msgContent.length() > 500) {
                    type = MessageType.IMAGE;
                }

                this.pastLogs.add(new LogEntry(
                    0,              
                    this.roomName,  
                    userName,       
                    msgContent,     
                    sentAt,         
                    type            
                ));
            }
        }
    }

    public String getRoomName() { return roomName; }
    public List<LogEntry> getPastLogs() { return pastLogs; }
}