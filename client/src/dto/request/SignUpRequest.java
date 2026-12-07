package dto.request;

import dto.type.DtoType; 
import java.util.Base64;

public class SignUpRequest extends DTO { 
    
    private String payload;

    /**
     * [수정] 11개 파라미터를 받는 생성자
     */
    public SignUpRequest(String id, String password, String nickname, String name, 
                         String sex, String birth, String phone, String address, 
                         String profileImagePath, String role, // (String 경로, String 역할 추가)
                         byte[] profileImageBytes) {
        
        // 부모(DTO)의 생성자 호출
        super(DtoType.SIGN_UP); 
        
        // --- 1. byte[] 이미지를 Base64 "텍스트"로 인코딩 ---
        String encodedImage;
        if (profileImageBytes != null) {
            encodedImage = Base64.getEncoder().encodeToString(profileImageBytes);
        } else {
            encodedImage = "null";
        }

        // --- 2. 플레이스홀더 텍스트를 "null"로 변경 ---
        String finalBirth = birth.equals("YYYY-MM-DD") ? "null" : birth;
        String finalPhone = phone.equals("010-XXXX-XXXX") ? "null" : phone;

        // --- 3. [수정] 11개 데이터를 payload 문자열로 생성 (|로 구분) ---
        this.payload = String.join("|", 
            id,                 // 1
            password,           // 2
            nickname,           // 3
            name,               // 4
            sex,                // 5
            finalBirth,         // 6
            finalPhone,         // 7
            address,            // 8
            profileImagePath,   // 9. (하드코딩된 "C:\" 경로)
            role,               // 10. (하드코딩된 "user")
            encodedImage        // 11. (Base64 인코딩된 이미지)
        );
    }

    // (getType()은 부모가 갖고 있으므로 삭제)

    @Override
    public String toString() {
        // super.toString()이 "SIGN_UP:"을 반환
        return super.toString() + this.payload; 
    }
}