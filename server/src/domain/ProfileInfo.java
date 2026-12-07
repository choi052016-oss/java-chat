package domain;

import java.util.Base64;

public class ProfileInfo {
    
    private String id;
    private String password;
    private String nickname;
    private String name;
    private String sex;
    private String birthday;
    private String phoneNumber;
    private String address;
    private String profileImagePath;
    private byte[] profileImage; // (바이트 배열)
    private String role;

    /**
     * [1] DB 조회용 생성자 (Server가 사용)
     * (이미지 데이터를 byte[]로 직접 받음)
     */
    public ProfileInfo(String id, String password, String nickname, String name, 
                       String sex, String birthday, String phoneNumber, String address, 
                       String profileImagePath, byte[] profileImage, String role) {
        this.id = id;
        this.password = password;
        this.nickname = nickname;
        this.name = name;
        this.sex = sex;
        this.birthday = (birthday == null || birthday.equals("null")) ? null : birthday;
        this.phoneNumber = (phoneNumber == null || phoneNumber.equals("null")) ? null : phoneNumber;
        this.address = (address == null || address.equals("null")) ? null : address;
        this.profileImagePath = (profileImagePath == null || profileImagePath.equals("null")) ? null : profileImagePath;
        this.profileImage = profileImage;
        this.role = role;
    }
    
    /**
     * [2] 통신 파싱용 생성자 (Client가 사용 - 오류 해결 부분)
     * (이미지 데이터를 String(Base64)으로 받아서 byte[]로 변환)
     */
    public ProfileInfo(String id, String password, String nickname, String name, 
            String sex, String birthday, String phoneNumber, String address, 
            String profileImagePath, String encodedImage, String role) {
        
        // 위의 기본 생성자를 먼저 호출 (이미지는 null로)
        this(id, password, nickname, name, sex, birthday, phoneNumber, address, profileImagePath, (byte[])null, role);
        
        // 문자열로 된 이미지를 byte[]로 변환하여 저장
        if (encodedImage != null && !encodedImage.equals("null") && !encodedImage.isEmpty()) {
            try {
                this.profileImage = Base64.getDecoder().decode(encodedImage);
            } catch (IllegalArgumentException e) {
                System.err.println("ProfileInfo: 이미지 디코딩 실패 (ID: " + id + ")");
                this.profileImage = null;
            }
        }
    }

    // --- Getter ---
    public String getId() { return id; }
    public String getPassword() { return password; }
    public String getNickname() { return nickname; }
    public String getName() { return name; }
    public String getSex() { return sex; }
    public String getBirthday() { return birthday; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddress() { return address; }
    public String getProfileImagePath() { return profileImagePath; }
    public byte[] getProfileImage() { return profileImage; }
    public String getRole() { return role; }

    // --- toString (서버 전송용) ---
    @Override
    public String toString() {
        String encodedImage = "null";
        if (profileImage != null) {
            encodedImage = Base64.getEncoder().encodeToString(profileImage);
        }
        
        return String.join("|", 
            id, password, nickname, name, sex, 
            (birthday != null ? birthday : "null"), 
            (phoneNumber != null ? phoneNumber : "null"), 
            (address != null ? address : "null"),
            (profileImagePath != null ? profileImagePath : "null"),
            encodedImage,
            role
        );
    }
}