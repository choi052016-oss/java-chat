package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class ChangeIdRequest extends DTO {
    
    private String userId;   // (현재 아이디)
    private String password; // (비밀번호)
    private String newId;    // (새로운 아이디)

    /**
     * [1] 클라이언트용 생성자
     * @param userId   현재 사용 중인 아이디
     * @param password 본인 확인용 비밀번호
     * @param newId    변경할 새로운 아이디
     */
    public ChangeIdRequest(String userId, String password, String newId) {
        super(DtoType.CHANGE_ID);
        this.userId = userId;
        this.password = password;
        this.newId = newId;
    }
    
    /**
     * [2] 서버 파싱용 생성자
     * (메시지 형식: "userId,password,newId")
     */
    public ChangeIdRequest(String message) {
        super(DtoType.CHANGE_ID);
        // 콤마(,)를 기준으로 3개로 분리
        String[] parts = message.split(",", 3);
        
        if (parts.length == 3) {
            this.userId = parts[0];
            this.password = parts[1];
            this.newId = parts[2];
        }
    }

    public String getUserId() { return userId; }
    public String getPassword() { return password; }
    public String getNewId() { return newId; }

    @Override
    public String toString() {
        // "CHANGE_ID:userId,password,newId"
        return super.toString() + userId + "," + password + "," + newId;
    }
}