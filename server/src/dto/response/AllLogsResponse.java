package dto.response;

import domain.LogEntry;
import dto.type.DtoType;

import java.util.List;

/**
 * [신규] 서버가 클라이언트에게 "전체 로그 목록"을 전송하는 DTO
 */
public class AllLogsResponse extends DTO {

    private String payload = "";

    public AllLogsResponse(List<LogEntry> logs) {
        super(DtoType.ALL_LOGS_RESPONSE);
        
        // "ALL_LOGS_RESPONSE:로그1|로그2|로그3"
        // (로그1 = "id,시간,방,유저,메시지")
        
        if (logs != null && logs.size() > 0) {
            StringBuilder sb = new StringBuilder();
            for (LogEntry log : logs) {
                // (메시지 내용에 |가 있을 수 있으므로 ,로 대체)
                String safeMessage = log.getMessage().replace("|", ",");
                
                sb.append(log.getLogId());
                sb.append(",");
                sb.append(log.getSentAt());
                sb.append(",");
                sb.append(log.getRoomName());
                sb.append(",");
                sb.append(log.getUserName());
                sb.append(",");
                sb.append(safeMessage);
                sb.append("|"); // 로그 구분자
            }
            sb.deleteCharAt(sb.length() - 1); // 마지막 | 제거
            this.payload = sb.toString();
        }
    }

    @Override
    public String toString() {
        return super.toString() + this.payload;
    }
}