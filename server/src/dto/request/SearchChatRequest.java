package dto.request;

import dto.type.DtoType;
import dto.response.*;

public class SearchChatRequest extends DTO {
    private String roomName;
    private String keyword;

    public SearchChatRequest(String roomName, String keyword) {
        super(DtoType.SEARCH_CHAT); // ★ 이 타입이 중요함
        this.roomName = roomName;
        this.keyword = keyword;
    }

    public String getRoomName() { return roomName; }
    public String getKeyword() { return keyword; }

    @Override
    public String toString() {
        // 서버가 "방이름,검색어" 로 쪼개서 읽을 수 있게 포맷팅
        return getType() + ":" + roomName + "," + keyword;
    }
}