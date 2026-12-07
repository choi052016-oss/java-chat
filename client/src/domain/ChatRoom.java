package domain;

import java.io.Serializable;
import java.util.List;
import java.util.Vector;

public class ChatRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private List<User> users;
    private boolean isAnonymous;
    private String region;
    private String category;
    private int roomType; // 0: 일반, 1: 1:1
    
    private int userCount = 0; // 인원수 저장용

    public ChatRoom(String name, boolean isAnonymous, String region, String category, int roomType) {
        this.name = name;
        this.users = new Vector<>();
        this.isAnonymous = isAnonymous;
        this.region = region;
        this.category = category;
        this.roomType = roomType;
    }

    public void addUser(User user) {
        this.users.add(user);
        this.userCount = this.users.size();
    }

    public void removeUser(User user) {
        this.users.remove(user);
        this.userCount = this.users.size();
    }

    // Getter
    public String getName() { return name; }
    public List<User> getUsers() { return users; }
    public boolean ieExistUser() { return !users.isEmpty(); }
    public String getRegion() { return region; }
    public String getCategory() { return category; }
    public boolean isAnonymous() { return isAnonymous; }
    
    // [오류 해결] 이 메서드가 없어서 InitDataResponse에서 에러가 났습니다.
    public int getRoomType() { return roomType; }

    public int getUserCount() {
        if (users != null && !users.isEmpty()) {
            return users.size();
        }
        return userCount;
    }
    
    public void setUserCount(int count) {
        this.userCount = count;
    }

    /**
     * [프로토콜 정의] 
     * 순서: 방이름, 익명여부, 인원수, 지역, 카테고리, 방타입
     * (이 순서를 클라이언트와 서버가 똑같이 지켜야 합니다)
     */
    @Override
    public String toString() {
        return name + "," + isAnonymous + "," + getUserCount() + "," + region + "," + category + "," + roomType;
    }
}