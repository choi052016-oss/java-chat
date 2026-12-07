package dto.response;

import domain.ProfileInfo;
import dto.type.DtoType;
import java.util.ArrayList;
import java.util.List;

public class AllProfilesResponse extends DTO {

    private List<ProfileInfo> profiles = new ArrayList<>();
    
    // ---------------------------------------------------------------
    // [1] 서버용 생성자: DB에서 조회한 List<ProfileInfo>를 받아서 객체 생성
    // ---------------------------------------------------------------
    public AllProfilesResponse(DtoType type, List<ProfileInfo> profiles) {
        super(type);
        this.profiles = profiles;
    }

    // ---------------------------------------------------------------
    // [2] 클라이언트용 생성자: 서버가 보낸 문자열(message)을 받아서 파싱
    // ---------------------------------------------------------------
    public AllProfilesResponse(String message) {
        super(DtoType.ALL_PROFILES_RESPONSE); // (기본값, 실제론 서버가 보낸 타입 따름)
        
        // message 형식: "프로필1!프로필2!프로필3"
        if (message == null || message.isEmpty()) return; 

        String[] profileStrings = message.split("!"); 
        
        for (String profileData : profileStrings) {
            // 11개 데이터로 분리
            String[] parts = profileData.split("\\|", 11); 
            
            if (parts.length >= 10) { // 최소 10개 이상이면 처리
                // 11번째(ROLE)가 없으면 USER로 처리하는 안전장치 포함
                String role = (parts.length >= 11) ? parts[10] : "USER";
                
                this.profiles.add(new ProfileInfo(
                    parts[0], parts[1], parts[2], parts[3], parts[4], 
                    parts[5], parts[6], parts[7], parts[8], parts[9], 
                    role
                ));
            }
        }
    }

    public List<ProfileInfo> getProfiles() { return profiles; }
    
    // ---------------------------------------------------------------
    // [3] 서버용 toString: 전송할 때 문자열로 변환
    // ---------------------------------------------------------------
    @Override
    public String toString() {
        // 리스트가 비어있으면 헤더만 반환
        if (profiles == null || profiles.isEmpty()) {
            return super.toString();
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()); // "TYPE:"
        
        for (int i = 0; i < profiles.size(); i++) {
            sb.append(profiles.get(i).toString()); // 각 프로필의 toString() 호출
            if (i < profiles.size() - 1) {
                sb.append("!"); // 프로필 간 구분자는 느낌표(!)
            }
        }
        return sb.toString();
    }
}