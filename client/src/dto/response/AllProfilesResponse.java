package dto.response;

import domain.ProfileInfo;
import dto.request.DTO; 
import dto.type.DtoType;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class AllProfilesResponse extends DTO {

    private List<ProfileInfo> profiles = new ArrayList<>();

    public AllProfilesResponse(String message) {
        super(DtoType.ALL_PROFILES_RESPONSE); 
        
        if (message == null || message.isEmpty()) {
            System.out.println("[Client] 받은 회원 목록 데이터가 비어있습니다.");
            return; 
        }

        System.out.println("[Client] 회원 목록 데이터 수신됨 (파싱 시작)");
        
        // 1. 사용자별로 분리 (!)
        String[] profileStrings = message.split("!"); 
        
        for (String profileData : profileStrings) {
            try {
                // 2. 필드별로 분리 (|) - limit -1을 줘서 빈 값도 포함시킴
                String[] parts = profileData.split("\\|", -1); 
                
                // [디버깅] 데이터 개수 확인
                // System.out.println(" - 사용자 데이터(" + parts.length + "개): " + profileData);

                // [수정] 최소 10개 이상이면 처리하도록 완화 (ROLE이 없거나 잘려도 처리)
                if (parts.length >= 10) {
                    
                    String id = parts[0];
                    String pw = parts[1];
                    String nick = parts[2];
                    String name = parts[3];
                    String sex = parts[4];
                    String birth = parts[5];
                    String phone = parts[6];
                    String addr = parts[7];
                    String path = parts[8];
                    String encodedImg = parts[9];
                    
                    // 11번째(ROLE)가 있으면 쓰고, 없으면 "USER"로 기본값 설정
                    String role = (parts.length >= 11) ? parts[10] : "USER";

                    // 이미지 디코딩 (실패해도 null로 처리하고 진행)
                    byte[] imageBytes = null;
                    if (!"null".equals(encodedImg) && !encodedImg.isEmpty()) {
                        try {
                            imageBytes = Base64.getDecoder().decode(encodedImg);
                        } catch (Exception e) { 
                            System.err.println("   -> 이미지 디코딩 실패 (무시함): " + id);
                            imageBytes = null; 
                        }
                    }

                    // 리스트에 추가
                    this.profiles.add(new ProfileInfo(
                        id, pw, nick, name, sex, birth, phone, addr, path, imageBytes, role
                    ));
                    
                } else {
                     System.err.println("[Client] ⚠️ 데이터 부족으로 무시됨 (" + parts.length + "개): " + profileData);
                }
            } catch (Exception e) {
                System.err.println("[Client] ⚠️ 프로필 파싱 중 치명적 오류: " + e.getMessage());
                e.printStackTrace();
            }
        }
        System.out.println("[Client] 총 " + profiles.size() + "명의 프로필 파싱 완료.");
    }
    
    public List<ProfileInfo> getProfiles() { return profiles; }
}