package dto.response;

import domain.LogEntry;
import dto.type.DtoType;
import dto.type.MessageType;
import java.util.ArrayList;
import java.util.List;
import dto.request.DTO;

public class SearchResultResponse extends DTO {
    private String roomName;
    private List<LogEntry> searchLogs;

    // [클라이언트용 생성자] 문자열 파싱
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
                        // 로그 포맷: ID,방,이름,메시지,타입,시간
                        // 메시지에 쉼표가 있을 수 있으므로 limit을 안 둠 (특수문자 처리 필요하지만 일단 진행)
                        // 아까 서버에서 replace로 콤마를 치환했으므로 안전함
                        String[] l = logStr.split(","); 
                        
                        if (l.length >= 6) {
                            LogEntry entry = new LogEntry(
                                Integer.parseInt(l[0]), // id
                                l[1], // room
                                l[2], // user
                                l[3].replace("，", ",").replace("＾", "^"), // 특수문자 복원
                                l[5], // time (순서 주의: 서버가 타입 다음에 시간을 보냄)
                                MessageType.valueOf(l[4]) // type
                            );
                            this.searchLogs.add(entry);
                        }
                    } catch (Exception e) {
                        System.out.println("로그 파싱 에러: " + logStr);
                    }
                }
            }
        }
    }

    public String getRoomName() { return roomName; }
    public List<LogEntry> getSearchLogs() { return searchLogs; }
}