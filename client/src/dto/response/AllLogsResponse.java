package dto.response;

import domain.LogEntry;
import dto.request.DTO;
import dto.type.DtoType;
import dto.type.MessageType;

import java.util.ArrayList;
import java.util.List;

public class AllLogsResponse extends DTO {

    private List<LogEntry> allLogs = new ArrayList<>();

    public AllLogsResponse(String message) {
        super(DtoType.ALL_LOGS_RESPONSE);
        
        if (message.isEmpty()) return; 

        String[] logs = message.split("\\|");
        
        for (String log : logs) {
            String[] logParts = log.split(",", 6); 

            if (logParts.length >= 5) {
                try {
                    int id = Integer.parseInt(logParts[0]);
                    String sentAt = logParts[1];
                    String roomName = logParts[2];
                    String userName = logParts[3];
                    
                    MessageType type = MessageType.CHAT;
                    String msgContent = "";

                    if (logParts.length == 6) {
                        try { type = MessageType.valueOf(logParts[4]); } 
                        catch (Exception e) { type = MessageType.CHAT; }
                        msgContent = logParts[5];
                    } else {
                        msgContent = logParts[4];
                    }

                    // [★핵심 수정: 이미지 자동 감지]
                    // 서버가 CHAT이라고 우겨도, 내용이 너무 길면(Base64) IMAGE로 강제 변경
                    if (type == MessageType.CHAT && msgContent.length() > 500) {
                        type = MessageType.IMAGE;
                    }

                    this.allLogs.add(new LogEntry(
                        id, 
                        roomName, 
                        userName, 
                        msgContent, 
                        sentAt, 
                        type
                    ));
                    
                } catch (NumberFormatException e) {
                      System.err.println("Log ID 파싱 실패: " + logParts[0]);
                }
            }
        }
    }

    public List<LogEntry> getAllLogs() { return allLogs; }
}