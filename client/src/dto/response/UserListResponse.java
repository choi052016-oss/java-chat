package dto.response;

import domain.User;
import dto.request.DTO;
import dto.type.DtoType;

import java.util.ArrayList;
import java.util.List;

public class UserListResponse extends DTO {

    private String chatRoomName;
    private List<User> users;

    // [1] 서버용 생성자
    public UserListResponse(String chatRoomName, List<User> users) {
        super(DtoType.USER_LIST);
        this.chatRoomName = chatRoomName;
        this.users = users;
    }

    // [2] 클라이언트용 생성자 (파싱)
    public UserListResponse(String message) {
        super(DtoType.USER_LIST);
        // message 형식: "방이름+id1,name1,status1|id2,name2,status2"
        String[] parts = message.split("\\+", 2);
        
        if (parts.length >= 1) {
            this.chatRoomName = parts[0];
        }
        
        this.users = new ArrayList<>();
        if (parts.length >= 2 && !parts[1].isEmpty()) {
            String[] userStrings = parts[1].split("\\|");
            for (String uStr : userStrings) {
                // "id,name,status(1/0)"
                String[] uParts = uStr.split(",");
                if (uParts.length >= 2) {
                    User u = new User(uParts[0], uParts[1]);
                    // [수정] 3번째 데이터(상태)가 있으면 설정
                    if (uParts.length >= 3) {
                        boolean isOnline = "1".equals(uParts[2]);
                        u.setOnline(isOnline);
                    }
                    this.users.add(u);
                }
            }
        }
    }

    public String getChatRoomName() { return chatRoomName; }
    public List<User> getUsers() { return users; }

    // [서버용] toString 수정
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()); // "USER_LIST:"
        sb.append(chatRoomName).append("+");
        
        if (users != null) {
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                // [수정] id,name,status(1/0) 형태로 조립
                sb.append(u.getId()).append(",")
                  .append(u.getName()).append(",")
                  .append(u.isOnline() ? "1" : "0"); // 상태 추가
                
                if (i < users.size() - 1) {
                    sb.append("|");
                }
            }
        }
        return sb.toString();
    }
}