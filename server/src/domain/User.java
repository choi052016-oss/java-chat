package domain;

import java.util.Date;
import java.net.Socket;
import dto.request.LoginRequest; 

public class User {

    private String id;
    private String name; 
    private String password; 
    private String role; 
    private byte[] profileImage; 
    private boolean isOnline; // [추가] 온라인 여부

    private Socket socket; 
    private Date createdAt; 

    // [1] DB 조회용 생성자
    public User(String id, String nickname, String password, String role, byte[] profileImage) {
        this.id = id;
        this.name = nickname; 
        this.password = password;
        this.role = role;
        this.profileImage = profileImage;
        this.createdAt = new Date(); 
        this.isOnline = false; // 기본값
    }

    // [2] 서버 접속용 생성자
    public User(Socket socket, LoginRequest req) {
        this.socket = socket;
        this.id = req.getId();
        this.createdAt = new Date();
        this.isOnline = true; // 접속했으므로 true
    }
    
    // (호환성 생성자들)
    public User(String id, String name) { this(id, name, null, "USER", null); }
    public User(String id, String name, String date) { this(id, name, null, "USER", null); }
    public User(String id, String nickname, String password, String role) { this(id, nickname, password, role, null); }

    // --- Getter ---
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public Socket getSocket() { return socket; }
    public Date getCreatedAt() { return createdAt; }
    public byte[] getProfileImage() { return profileImage; }
    public boolean isOnline() { return isOnline; } // [추가]

    // --- Setter ---
    public void setRole(String role) { this.role = role; }
    public void setSocket(Socket socket) { this.socket = socket; }
    public void setName(String name) { this.name = name; }
    public void setProfileImage(byte[] profileImage) { this.profileImage = profileImage; }
    public void setOnline(boolean isOnline) { this.isOnline = isOnline; } // [추가]

    // [입퇴장 메시지]
    public String getEnterString() { return ">> " + this.name + " 님이 입장했습니다."; }
    public String getExitString() { return "<< " + this.name + " 님이 퇴장했습니다."; }
}