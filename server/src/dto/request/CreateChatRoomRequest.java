package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class CreateChatRoomRequest extends DTO {
    
    private String name;
    private String userId;
    private boolean isAnonymous;
    private String region;
    private String category;

    // [1] 클라이언트용
    public CreateChatRoomRequest(String name, String userId, boolean isAnonymous, String region, String category) {
        super(DtoType.CREATE_CHAT);
        this.name = name;
        this.userId = userId;
        this.isAnonymous = isAnonymous;
        this.region = region;
        this.category = category;
    }
    
    // [2] 서버 파싱용
    public CreateChatRoomRequest(String message) {
        super(DtoType.CREATE_CHAT);
        // "방이름,ID,익명여부,지역,카테고리"
        String[] parts = message.split(",", 5);
        if (parts.length >= 2) {
            this.name = parts[0];
            this.userId = parts[1];
            
            if (parts.length >= 3) this.isAnonymous = Boolean.parseBoolean(parts[2]);
            else this.isAnonymous = false;

            if (parts.length >= 4) this.region = parts[3];
            else this.region = "전체";

            if (parts.length >= 5) this.category = parts[4];
            else this.category = "기타";
        }
    }

    public String getName() { return name; }
    public String getUserId() { return userId; }
    public boolean isAnonymous() { return isAnonymous; }
    public String getRegion() { return region; }
    public String getCategory() { return category; }

    @Override
    public String toString() {
        return super.toString() + name + "," + userId + "," + isAnonymous + "," + region + "," + category;
    }
}