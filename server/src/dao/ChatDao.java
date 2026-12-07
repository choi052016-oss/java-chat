package dao;

import domain.ChatRoom;
import domain.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChatDao {

    private List<User> users = new ArrayList<>(); // 접속 중인 모든 사용자 리스트

    private List<ChatRoom> chatRooms = new ArrayList<>();

    private ChatRoom lobby; // 로비 채팅방 정보 (로비를 계속 거쳐 다니니 로비 정보 저장)

    public final static String LOBBY_CHAT_NAME = "Lobby";

    public ChatDao() {
        // [수정] ChatRoom 생성자가 변경되었으므로, 로비도 모든 정보를 넣어서 생성해야 합니다.
        // 순서: 이름, 익명여부(false), 지역(전체), 카테고리(로비), 방타입(0:일반)
        lobby = new ChatRoom(LOBBY_CHAT_NAME, false, "전체", "로비", 0);
    }

    public void addUser(User user) {
        users.add(user);
    }

    public void addChatRoom(ChatRoom chatRoom) {
        chatRooms.add(chatRoom);
    }

    public Optional<User> findUserById(String id) {
        return users.stream().filter(user -> user.getId().equals(id)).findAny();
    }

    public Optional<ChatRoom> findChatRoomByName(String name) {
        return chatRooms.stream()
                .filter(chatRoom -> chatRoom.getName().equals(name))
                .findAny();
    }

    public ChatRoom getLobby() {
        return lobby;
    }

    public List<User> getUsers() {
        return users;
    }

    public Optional<User> getUser(String userId) {
        return users.stream().filter(user -> user.getId().equals(userId)).findAny();
    }

    public List<ChatRoom> getChatRooms() { return chatRooms; }
}