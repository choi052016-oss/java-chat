package dto.request;

import dto.type.DtoType;
import dto.response.DTO; // [수정] DTO 클래스를 response 패키지에서 임포트

public class LoginRequest extends DTO {

    String id;
    String password; // [추가] password 필드

    /**
     * 1. 클라이언트(LoginFrame)에서 호출하는 생성자
     * (예: new LoginRequest("choi", "1234"))
     */
    public LoginRequest(String id, String password) { // [수정]
        super(DtoType.LOGIN);
        this.id = id;
        this.password = password;
    }

    /**
     * 2. 서버(ServerThread)에서 호출하는 생성자
     * (message는 "choi,1234" 같은 문자열)
     */
    public LoginRequest(String message) {
        super(DtoType.LOGIN);
        String[] parts = message.split(",", 2); // 2조각으로 자름
        if (parts.length == 2) {
            this.id = parts[0];
            this.password = parts[1]; // [수정]
        }
    }

    /**
     * 3. [추가] ServerThread가 req.getId()를 호출하기 위해 필요
     */
    public String getId() {
        return id;
    }

    /**
     * 4. [추가] ServerThread가 req.getPassword()를 호출하기 위해 필요
     */
    public String getPassword() {
        return password;
    }

    /**
     * MessageSender가 "LOGIN:id,password" 문자열을 만들 때 호출
     */
    @Override
    public String toString() {
        return super.toString() + id + "," + password; // [수정]
    }
}