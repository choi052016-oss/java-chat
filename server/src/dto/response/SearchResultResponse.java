package dto.response;

import domain.LogEntry;
import dto.type.DtoType;
import java.util.ArrayList;
import java.util.List;
import dto.type.MessageType;

public class SearchResultResponse extends DTO {
    private String roomName;
    private List<LogEntry> searchLogs;

    // [서버용]
    public SearchResultResponse(String roomName, List<LogEntry> searchLogs) {
        super(DtoType.SEARCH_RESULT);
        this.roomName = roomName;
        this.searchLogs = searchLogs;
    }

    // [클라이언트용] 파싱
    public SearchResultResponse(String message) {
        super(DtoType.SEARCH_RESULT);
        this.searchLogs = new ArrayList<>();
        // 포맷: 방이름|로그1^로그2^...
        String[] parts = message.split("\\|", 2);
        if (parts.length >= 1) {
            this.roomName = parts[0];
            if (parts.length >= 2 && !parts[1].isEmpty()) {
                String[] logs = parts[1].split("\\^");
                for (String logStr : logs) {
                    try {
                        String[] l = logStr.split(",", 6); // ID,방,이름,메시지,타입,시간
                        if (l.length >= 6) {
                            LogEntry entry = new LogEntry(
                                Integer.parseInt(l[0]), l[1], l[2], l[3], 
                                l[5], // 시간
                                MessageType.valueOf(l[4])
                            );
                            this.searchLogs.add(entry);
                        }
                    } catch (Exception e) {}
                }
            }
        }
    }

    public String getRoomName() { return roomName; }
    public List<LogEntry> getSearchLogs() { return searchLogs; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getType()).append(":").append(roomName).append("|");
        if (searchLogs != null) {
            for (int i = 0; i < searchLogs.size(); i++) {
                LogEntry l = searchLogs.get(i);
                // 로그 포맷: ID,방,이름,메시지,타입,시간
                sb.append(l.getLogId()).append(",")
                  .append(l.getRoomName()).append(",")
                  .append(l.getUserName()).append(",")
                  .append(l.getMessage().replace(",", "，").replace("^", "＾")).append(",") // 특수문자 치환
                  .append(l.getMessageType()).append(",")
                  .append(l.getSentAt());
                if (i < searchLogs.size() - 1) sb.append("^");
            }
        }
        return sb.toString();
    }
}