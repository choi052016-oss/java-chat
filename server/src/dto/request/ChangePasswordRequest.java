package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class ChangePasswordRequest extends DTO {
    
    // 사용자님이 원하시는 변수명 유지
    private String userPassword; // (현재 비밀번호)
    private String id;           // (아이디)
    private String newPassword;  // (새로운 비밀번호)

    /**
     * [1] 클라이언트용 생성자
     * 순서: (현재비번, 아이디, 새비번)
     */
    public ChangePasswordRequest(String userPassword, String id, String newPassword) {
        super(DtoType.CHANGE_PASSWORD);
        this.userPassword = userPassword;
        this.id = id;
        this.newPassword = newPassword;
    }
    
    /**
     * [2] 서버 파싱용 생성자
     * (메시지 형식: "userPassword,id,newPassword")
     */
    public ChangePasswordRequest(String message) {
        super(DtoType.CHANGE_PASSWORD);
        // 콤마(,)를 기준으로 3개로 분리
        String[] parts = message.split(",", 3);
        
        if (parts.length == 3) {
            this.userPassword = parts[0]; // 0: 현재비번
            this.id = parts[1];           // 1: 아이디
            this.newPassword = parts[2];  // 2: 새비번
        }
    }

    // --- Getter ---
    public String getUserPassword() { return userPassword; }
    public String getId() { return id; }
    public String getNewPassword() { return newPassword; }

    @Override
    public String toString() {
        // 순서: 현재비번, 아이디, 새비번
        return super.toString() + userPassword + "," + id + "," + newPassword;
    }
}