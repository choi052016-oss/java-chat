package service;

import database.LogDB; 
import database.ChatRoomDB; 
import database.register; // User Profile/Auth DAO (기존 register 유지)
import database.AdminDAO; // ★ [추가] Admin 기능 DAO
import domain.LogEntry; 
import domain.ProfileInfo; 
import dto.type.MessageType;

import java.util.List; 
import java.util.ArrayList; 
import java.io.IOException; 
import java.util.Optional; 
import app.Application; 
import dao.ChatDao;
import domain.ChatRoom;
import domain.User;
import exception.ChatRoomExistException;
import exception.ChatRoomNotFoundException;
import exception.UserNotFoundException;
import java.net.Socket; 

public class ChatService {

    ChatDao chatDao;
    LogDB logDB; 
    ChatRoomDB chatRoomDB; 
    register registerDAO; 
    AdminDAO adminDAO; // ★ [추가] AdminDAO 필드

    public ChatService(ChatDao chatDao) {
        this.chatDao = chatDao;
        this.logDB = new LogDB();
        this.chatRoomDB = new ChatRoomDB(); 
        this.registerDAO = new register(); 
        this.adminDAO = new AdminDAO(); // ★ [추가] AdminDAO 초기화
        
        List<ChatRoom> savedRooms = chatRoomDB.loadAllChatRooms();
        for (ChatRoom room : savedRooms) {
            if (!room.getName().equals(ChatDao.LOBBY_CHAT_NAME)) {
                chatDao.addChatRoom(room);
            }
        }
    }

    // [1:1 채팅방] (로직 변경 없음)
    public String requestPrivateChat(String requesterId, String targetId) {
        String existingRoom = chatRoomDB.findPrivateChatRoom(requesterId, targetId);
        
        if (existingRoom != null) {
            if (chatDao.findChatRoomByName(existingRoom).isEmpty()) {
                 ChatRoom room = new ChatRoom(existingRoom, false, "-", "-", 1);
                 room.setUserCount(2); 
                 chatDao.addChatRoom(room);
            }
            return existingRoom;
        }
        
        String roomName = (requesterId.compareTo(targetId) < 0) 
                ? "Private_" + requesterId + "_" + targetId 
                : "Private_" + targetId + "_" + requesterId;
        
        try {
            ChatRoom chatRoom = new ChatRoom(roomName, false, "-", "-", 1); 
            
            User requester = getUser(requesterId);
            User target = getUser(targetId);
            
            if (requester != null) chatRoom.addUser(requester);
            if (target != null) chatRoom.addUser(target);
            
            chatRoom.setUserCount(chatRoom.getUsers().size());
            
            chatDao.addChatRoom(chatRoom);
            
            chatRoomDB.createChatRoom(roomName, requesterId, false, "-", "-", 1);
            if (target != null) chatRoomDB.addMember(roomName, targetId); 
            
            return roomName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ================================================================
    // [일반 채팅방 로직]
    // ================================================================
    
    public ChatRoom createChatRoom(String chatRoomName, String userId, boolean isAnonymous, String region, String category) throws ChatRoomExistException { 
        Optional<ChatRoom> findChatRoom = chatDao.getChatRooms().stream().filter(chatRoom -> chatRoom.getName().equals(chatRoomName)).findAny(); 
        
        if (findChatRoom.isEmpty()) { 
            ChatRoom chatRoom = new ChatRoom(chatRoomName, isAnonymous, region, category, 0); 
            User creator = getUser(userId);
            if (creator != null) {
                chatRoom.addUser(creator);
            }
            chatRoom.setUserCount(chatRoom.getUsers().size());
            chatDao.addChatRoom(chatRoom); 
            chatRoomDB.createChatRoom(chatRoomName, userId, isAnonymous, region, category, 0); 
            return chatRoom; 
        } else { 
            throw new ChatRoomExistException(chatRoomName); 
        } 
    }
    
    public ChatRoom createChatRoom(String chatRoomName, String userId) throws ChatRoomExistException {
        return createChatRoom(chatRoomName, userId, false, "전체", "기타");
    }
    public ChatRoom createChatRoom(String chatRoomName, String userId, boolean isAnonymous) throws ChatRoomExistException {
        return createChatRoom(chatRoomName, userId, isAnonymous, "전체", "기타");
    }

    // [입장]
    public void enterChatRoom(String chatRoomName, String userId) throws UserNotFoundException, ChatRoomNotFoundException { 
        Optional<User> findUser = chatDao.findUserById(userId); 
        if (findUser.isEmpty()) throw new UserNotFoundException(userId); 
        
        List<ChatRoom> chatRooms = chatDao.getChatRooms(); 
        Optional<ChatRoom> findChatRoom = chatRooms.stream().filter(chatRoom -> chatRoom.getName().equals(chatRoomName)).findAny(); 
        
        if (findChatRoom.isEmpty()) throw new ChatRoomNotFoundException(chatRoomName); 
        
        ChatRoom room = findChatRoom.get();
        room.addUser(findUser.get()); 
        room.setUserCount(room.getUsers().size());
        
        if (!chatRoomName.equals(ChatDao.LOBBY_CHAT_NAME)) { 
            chatRoomDB.addMember(chatRoomName, userId); 
        }
    }

    // [퇴장]
    public User exitChatRoom(String chatRoomName, String userId) throws UserNotFoundException, ChatRoomNotFoundException { 
        Optional<ChatRoom> chatRoom = chatDao.findChatRoomByName(chatRoomName); 
        if (chatRoom.isEmpty()) throw new ChatRoomNotFoundException(chatRoomName); 
        
        Optional<User> findUser = chatRoom.get().getUsers().stream().filter(user -> user.getId().equals(userId)).findAny(); 
        if (findUser.isEmpty()) throw new UserNotFoundException(userId); 
        
        List<User> users = chatRoom.get().getUsers(); 
        users.remove(findUser.get()); 
        
        chatRoom.get().setUserCount(users.size());
        
        if (!chatRoomName.equals(ChatDao.LOBBY_CHAT_NAME)) { 
            chatRoomDB.removeMember(chatRoomName, userId); 
        }
        
        if (!chatRoom.get().ieExistUser()) { 
            chatDao.getChatRooms().remove(chatRoom.get());
        } 
        return findUser.get(); 
    }

    // [수정] 방 삭제 (메모리/DB 동기화)
    public boolean deleteChatRoom(String roomName) {
        // 1. DB에서 삭제
        boolean dbResult = chatRoomDB.deleteChatRoom(roomName); 
        
        // 2. 서버 메모리 목록에서 삭제
        java.util.Optional<ChatRoom> target = chatDao.findChatRoomByName(roomName);
        if (target.isPresent()) {
            chatDao.getChatRooms().remove(target.get());
        }
        
        return dbResult;
    }
    
    // ================================================================
    // [관리자/인증 로직]
    // ================================================================
    
    // ★ [추가] 로그인 시 차단 상태 확인 (AdminDAO로 라우팅)
    public long isUserBanned(String userId) {
        return adminDAO.isBanned(userId);
    }
    
    // ★ [수정] 관리자 강퇴 기능 (AdminDAO로 호출)
    public void kickUser(String targetUserId) throws UserNotFoundException, IOException { 
        System.out.println("관리자에 의해 " + targetUserId + " 사용자 강퇴 절차 시작...");
        // 1. DB에 차단 기록 남기기
        adminDAO.banUser(targetUserId); 
        // 2. 현재 접속 끊기
        disconnect(targetUserId); 
    }
    
    // ================================================================
    // [조회 및 유틸리티]
    // ================================================================
    
    public User getRoomMember(String roomName, String userId) {
        if (roomName.equals(ChatDao.LOBBY_CHAT_NAME)) return getUser(userId);
        return getUser(userId); 
    }
    public List<ChatRoom> getChatRooms() { return chatRoomDB.loadAllChatRooms(); }
    public List<User> getChatRoomUsers(String chatRoomName) { 
        if (chatRoomName.equals(ChatDao.LOBBY_CHAT_NAME)) return chatDao.getLobby().getUsers();
        return chatRoomDB.getMembers(chatRoomName);
    }
    public void logMessage(String chatRoomName, String username, String message, MessageType type) { logDB.addLog(chatRoomName, username, message, type); }
    public List<LogEntry> getAllLogs() { return logDB.getAllLogs(); }
    public boolean deleteLog(int logId) { return logDB.deleteLog(logId); }
    public List<LogEntry> getLogsByRoomName(String roomName) { return logDB.getLogsByRoomName(roomName); }
    public boolean updateProfileImage(String userId, byte[] imageBytes) {
        boolean success = registerDAO.updateProfileImage(userId, imageBytes);
        if (success) { User user = getUser(userId); if (user != null) user.setProfileImage(imageBytes); }
        return success;
    }
    public List<User> getAllUsersWithStatus() {
        List<ProfileInfo> allProfiles = registerDAO.getAllProfiles();
        List<User> onlineUsers = chatDao.getUsers();
        List<String> onlineIds = new ArrayList<>();
        for (User u : onlineUsers) { onlineIds.add(u.getId()); }
        List<User> result = new ArrayList<>();
        for (ProfileInfo p : allProfiles) {
            User u = new User(p.getId(), p.getNickname(), null, p.getRole(), p.getProfileImage());
            if (onlineIds.contains(p.getId())) { u.setOnline(true); } else { u.setOnline(false); }
            result.add(u);
        }
        return result;
    }
    public boolean registerUser(String message) { 
        String[] parts = message.split("\\|", 11); 
        if (parts.length != 11) return false; 
        return registerDAO.registerUser(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8], parts[9], parts[10]); 
    }
    public void addUser(User user) { chatDao.addUser(user); }
    public void enterLobby(User user) { chatDao.getLobby().addUser(user); }
    public List<User> getUsers() { return chatDao.getUsers(); }
    public User getUser(String userId) { Optional<User> findUser = chatDao.findUserById(userId); if (findUser.isEmpty()) return null; return findUser.get(); }
    public ChatRoom getChatRoom(String chatRoomName) { if (chatRoomName.equals(ChatDao.LOBBY_CHAT_NAME)) return chatDao.getLobby(); Optional<ChatRoom> findChatRoom = chatDao.findChatRoomByName(chatRoomName); if (findChatRoom.isEmpty()) return null; return findChatRoom.get(); }
    public void disconnect(String userId) throws UserNotFoundException, IOException { 
        User findUser = this.getUser(userId); 
        if (findUser == null) throw new UserNotFoundException(userId); 
        List<ChatRoom> chatRooms = chatDao.getChatRooms(); 
        chatRooms.forEach(chatRoom -> chatRoom.removeUser(findUser)); 
        List<User> users = chatDao.getUsers(); 
        users.remove(findUser); 
        Socket clientSocket = findUser.getSocket(); 
        synchronized (Application.sockets) { 
            Application.sockets.remove(clientSocket); 
            if (clientSocket != null && !clientSocket.isClosed()) { clientSocket.close(); } 
        } 
    }
}