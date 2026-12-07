package dto.response;

import domain.LogEntry;
import dto.type.DtoType;

import java.util.List;

/**
 * [신규] 서버가 클라이언트에게 "과거 로그 목록"을 전송하는 DTO
 */
public class PastLogsResponse extends DTO {

    private String payload = "";

    public PastLogsResponse(String roomName, List<LogEntry> logs) {
        super(DtoType.PAST_LOGS);
        
        // "PAST_LOGS:방이름+로그1|로그2|로그3"
        // (로그1 = "시간,유저명,메시지")
        
        String logPayload = "";
        if (logs != null && logs.size() > 0) {
            for (LogEntry log : logs) {
                // (메시지 내용에 |가 있을 수 있으므로 ,로 변경)
                String safeMessage = log.getMessage().replace("|", ",");
                
                logPayload += log.getSentAt() + "," + log.getUserName() + "," + safeMessage + "|";
            }
            logPayload = logPayload.substring(0, logPayload.length() - 1); // 마지막 | 제거
        }
        
        this.payload = roomName + "+" + logPayload;
    }

    @Override
    public String toString() {
        return super.toString() + this.payload;
    }
}