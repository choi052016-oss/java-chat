package thread;

import app.Application;
import dao.ChatDao;
import domain.ChatRoom;
import domain.LogEntry;
import domain.User;
import domain.ProfileInfo;
import dto.request.*;
import dto.response.*;
import dto.type.DtoType;
import dto.type.MessageType;
import exception.ChatRoomExistException;
import exception.ChatRoomNotFoundException;
import exception.UserNotFoundException;
import service.ChatService;
import database.register;
import database.LogDB;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;

public class ServerThread extends Thread {

    Socket socket;
    ChatService chatService;
    String userId = null;
    register registerDAO;
    LogDB logDB;

    public ServerThread(Socket socket, ChatService chatService) {
        this.socket = socket;
        this.chatService = chatService;
        this.registerDAO = new register();
        this.logDB = new LogDB();
    }

    @Override
    public void run() {
        super.run();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            while (true) {
                String str = reader.readLine();
                if (str == null) {
                    System.out.println("Client disconnected: " + socket.getRemoteSocketAddress());
                    break;
                }
                System.out.println("▶ [Server] Raw Message Received: " + str);
                String[] token = str.split(":", 2);
                DtoType type = DtoType.valueOf(token[0]);
                String message = token[1];
                processReceiveMessage(type, message);
            }
        } catch (SocketException e) {
            System.out.println("Socket error (client forced exit): " + socket.getRemoteSocketAddress());
        } catch (Exception e) {
            System.out.println("--- Error in ServerThread.run() ---");
            e.printStackTrace();
        } finally {
            try {
                if (this.userId != null) {
                    System.out.println("Disconnecting user: " + this.userId);
                    chatService.disconnect(this.userId);
                    List<User> allUsers = chatService.getAllUsersWithStatus();
                    sendMessage(new UserListResponse(ChatDao.LOBBY_CHAT_NAME, allUsers));
                } else {
                    synchronized (Application.sockets) { Application.sockets.remove(socket); }
                    if (socket != null && !socket.isClosed()) socket.close();
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void processReceiveMessage(DtoType type, String message)
            throws UserNotFoundException, ChatRoomNotFoundException, ChatRoomExistException, IOException {

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        switch (type) {
            case LOGIN:
                LoginRequest loginReq = new LoginRequest(message);
                long remainSeconds = registerDAO.isBanned(loginReq.getId());
                if (remainSeconds > 0) {
                    long min = remainSeconds / 60; long sec = remainSeconds % 60;
                    out.println(DtoType.LOGIN_FAIL + ":" + "강퇴된 사용자입니다. (" + min + "분 " + sec + "초 후 로그인 가능)");
                    return;
                }
                User user = registerDAO.loginUser(loginReq.getId(), loginReq.getPassword());
                if (user == null) {
                    out.println(DtoType.LOGIN_FAIL + ":" + "아이디 또는 비밀번호가 올바르지 않습니다.");
                    return;
                }
                System.out.println("로그인 성공. (ID: " + user.getId() + ")");
                user.setSocket(socket); chatService.addUser(user); chatService.enterLobby(user); this.userId = user.getId();

                sendMessage(new MessageResponse(MessageType.ENTER, ChatDao.LOBBY_CHAT_NAME, user.getName(), user.getEnterString()));
                List<User> allUsers = chatService.getAllUsersWithStatus();
                sendMessage(new InitDataResponse(chatService.getChatRooms(), allUsers, user));
                sendMessage(new UserListResponse(ChatDao.LOBBY_CHAT_NAME, allUsers));
                break;

            case ENTER_CHAT:
                EnterChatRequest enterChatReq = new EnterChatRequest(message);
                String enterChatRoomName = enterChatReq.getChatRoomName();
                String enterUserId = enterChatReq.getUserId();

                chatService.enterChatRoom(enterChatRoomName, enterUserId);
                User enterUser = chatService.getRoomMember(enterChatRoomName, enterUserId);

                try {
                    List<LogEntry> pastLogs = logDB.getLogsByRoomName(enterChatRoomName);
                    if (pastLogs != null && pastLogs.size() > 0) {
                        PrintWriter p = new PrintWriter(socket.getOutputStream());
                        p.println(new PastLogsResponse(enterChatRoomName, pastLogs));
                        p.flush();
                    }
                } catch (Exception e) {
                    System.out.println("이전 대화 불러오기 실패: " + e.getMessage());
                }

                sendMessage(new MessageResponse(MessageType.ENTER, enterChatRoomName, enterUser.getName(), enterUser.getEnterString()));
                sendMessage(new UserListResponse(enterChatRoomName, chatService.getChatRoomUsers(enterChatRoomName)));
                sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                break;

            case EXIT_CHAT:
                ExitChatRequest exitChatReq = new ExitChatRequest(message);
                ChatRoom exitChatRoom = chatService.getChatRoom(exitChatReq.getChatRoomName());
                String exitChatRoomName = exitChatRoom.getName();
                User exitUser = chatService.getRoomMember(exitChatRoomName, exitChatReq.getUserId());

                chatService.exitChatRoom(exitChatReq.getChatRoomName(), exitChatReq.getUserId());

                if (exitChatRoom.ieExistUser()) {
                    sendMessage(new MessageResponse(MessageType.EXIT, exitChatRoom.getName(), exitUser.getName(), exitUser.getExitString()));
                    sendMessage(new UserListResponse(exitChatRoomName, chatService.getChatRoomUsers(exitChatRoomName)));
                }
                sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                break;

            case MESSAGE:
                String[] msgTokens = message.split(",", 4);
                if (msgTokens.length != 4) return;
                chatService.logMessage(msgTokens[1], msgTokens[2], msgTokens[3], MessageType.CHAT);
                sendMessage(new MessageResponse(MessageType.CHAT, msgTokens[1], msgTokens[2], msgTokens[3]));
                break;

            case IMAGE_CHAT:
                ImageMessageRequest imgReq = new ImageMessageRequest(message);
                String rName = imgReq.getChatRoomName(); String sId = imgReq.getSenderId(); String b64 = imgReq.getBase64Image();
                chatService.logMessage(rName, sId, b64, MessageType.IMAGE);
                ChatRoom room = chatService.getChatRoom(rName);
                if (room != null) {
                    ImageMessageResponse resp = new ImageMessageResponse(rName, sId, b64);
                    sendMessage(resp);
                }
                break;

            case CREATE_CHAT:
                CreateChatRoomRequest createChatRoomReq = new CreateChatRoomRequest(message);
                String creatorUserId = createChatRoomReq.getUserId();
                ChatRoom chatRoom = chatService.createChatRoom(createChatRoomReq.getName(), creatorUserId, createChatRoomReq.isAnonymous(), createChatRoomReq.getRegion(), createChatRoomReq.getCategory());
                chatService.enterChatRoom(chatRoom.getName(), creatorUserId);

                try {
                    PrintWriter p = new PrintWriter(socket.getOutputStream());
                    p.println(new CreateChatRoomResponse(chatRoom, creatorUserId));
                    p.flush();
                } catch (Exception e) {}

                sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                sendMessage(new UserListResponse(chatRoom.getName(), chatService.getChatRoomUsers(chatRoom.getName())));
                break;

            case ID_CHECK:
                boolean exists = registerDAO.isIdExists(message);
                out.println(exists ? DtoType.ID_CHECK_FAIL + ":" + message : DtoType.ID_CHECK_SUCCESS + ":" + message);
                break;
                
            case NICKNAME_CHECK:
                try {
                    // Message는 요청으로 받은 닉네임입니다.
                    boolean nickExists = registerDAO.isNicknameExists(message); 
                    
                    // [디버깅] 서버 콘솔에 DB 확인 결과를 남깁니다.
                    System.out.println("   -> [DB Check] Nickname: " + message + (nickExists ? " (중복됨)" : " (사용 가능)"));
                    
                    if (nickExists) {
                        out.println(DtoType.NICKNAME_CHECK_FAIL + ":" + message);
                    } else {
                        out.println(DtoType.NICKNAME_CHECK_SUCCESS + ":" + message);
                    }
                } catch (Exception e) {
                    // DB 조회 중 오류가 나면 클라이언트에게 FAIL 응답을 보냅니다.
                    System.out.println("❌ [Server] 닉네임 확인 중 오류 발생: " + e.getMessage());
                    out.println(DtoType.NICKNAME_CHECK_FAIL + ":" + message);
                }
                break;
                
            case FIND_ID:
                String[] findIdInfo = message.split(",");
                if (findIdInfo.length >= 2) {
                    String foundId = registerDAO.findIdByNameAndPhone(findIdInfo[0], findIdInfo[1]);
                    out.println(DtoType.FIND_RESULT + ":" + (foundId != null ? "찾은 아이디: " + foundId : "일치하는 정보가 없습니다."));
                }
                break;

            case FIND_PW:
                String[] findPwInfo = message.split(",");
                if (findPwInfo.length >= 3) {
                    String foundPw = registerDAO.findPwByIdNamePhone(findPwInfo[0], findPwInfo[1], findPwInfo[2]);
                    out.println(DtoType.FIND_RESULT + ":" + (foundPw != null ? "비밀번호는 [" + foundPw + "] 입니다." : "일치하는 정보가 없습니다."));
                }
                break;

            case SEARCH_CHAT:
                String[] searchInfo = message.split(",", 2);
                String searchRoomName = searchInfo[0];
                String keyword = searchInfo[1];
                List<LogEntry> searchResult = logDB.searchLogs(searchRoomName, keyword);
                PrintWriter p = new PrintWriter(socket.getOutputStream());
                p.println(new SearchResultResponse(searchRoomName, searchResult));
                p.flush();
                break;

            case INVITE_USER:
                String[] inv = message.split(",");
                chatService.enterChatRoom(inv[0], inv[1]);
                chatService.logMessage(inv[0], "SYSTEM", inv[1] + "님이 초대됨", MessageType.ENTER);
                sendMessage(new MessageResponse(MessageType.ENTER, inv[0], "SYSTEM", inv[1] + "님이 초대됨"));
                sendMessage(new UserListResponse(inv[0], chatService.getChatRoomUsers(inv[0])));
                sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                break;

            case GET_CHAT_ROOM_USERS:
                String targetRoomName = message;
                List<User> roomUsers = chatService.getChatRoomUsers(targetRoomName);
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(new UserListResponse(targetRoomName, roomUsers));
                sender.flush();
                break;

            case DELETE_LOG:
                try { int logId = Integer.parseInt(message); chatService.deleteLog(logId); System.out.println("로그 삭제 성공."); } catch (Exception e) {}
                break;

            case GET_ALL_PROFILES: sendMessage(new AllProfilesResponse(DtoType.ALL_PROFILES_RESPONSE, registerDAO.getAllProfiles())); break;
            case SEARCH_PROFILES: sendMessage(new AllProfilesResponse(DtoType.SEARCH_PROFILES_RESPONSE, registerDAO.searchProfiles(message))); break;
            case KICK_USER: try { chatService.kickUser(message); } catch (Exception e) {} break;
            case GET_ALL_LOGS: sendMessage(new AllLogsResponse(logDB.getAllLogs())); break;

            case SIGN_UP:
                boolean isSuccess = chatService.registerUser(message);
                out.println(isSuccess ? DtoType.SIGN_UP_SUCCESS : DtoType.SIGN_UP_FAIL);
                break;

            case CHANGE_PASSWORD:
                ChangePasswordRequest pwReq = new ChangePasswordRequest(message);
                if (registerDAO.updatePassword(pwReq.getId(), pwReq.getUserPassword(), pwReq.getNewPassword())) System.out.println("비번 변경 성공");
                break;

            case CHANGE_ID:
                ChangeIdRequest idReq = new ChangeIdRequest(message);
                if (registerDAO.updateId(idReq.getUserId(), idReq.getPassword(), idReq.getNewId())) System.out.println("ID 변경 성공");
                break;

            case CHAT_ROOM_LIST:
                sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                break;

            case UPDATE_PROFILE_IMAGE:
                UpdateProfileImageRequest upImg = new UpdateProfileImageRequest(message);
                if (chatService.updateProfileImage(upImg.getUserId(), upImg.getImageBytes())) {
                    List<User> updatedUsers = chatService.getAllUsersWithStatus();
                    sendMessage(new UserListResponse(ChatDao.LOBBY_CHAT_NAME, updatedUsers));
                    sendMessage(new AllProfilesResponse(DtoType.ALL_PROFILES_RESPONSE, registerDAO.getAllProfiles()));
                }
                break;

             // ServerThread.java 내부 switch문 수정

                // [관리자] 채팅방 강제 종료
                case DELETE_CHAT_ROOM:
                    String delRoomName = message;
                    System.out.println("⚠️ [관리자] 채팅방 강제 종료 요청: " + delRoomName);
                    
                    // 1. Service에 추가한 메서드 호출
                    boolean isDeleted = chatService.deleteChatRoom(delRoomName);
                    
                    if (isDeleted) {
                        // 2. 전체 방 목록 갱신 방송
                        sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                    }
                    break;
                    
                case REQ_PRIVATE_CHAT:
                    RequestPrivateChat req = new RequestPrivateChat(message);
                    String requesterId = req.getRequesterId();
                    String targetId = req.getTargetId();
                    
                    System.out.println("[Server] 1:1 요청 받음: " + requesterId + " -> " + targetId);

                    String pRoomName = chatService.requestPrivateChat(req.getRequesterId(), req.getTargetId());
                    
                    if (pRoomName != null) {
                        sendMessage(new ChatRoomListResponse(chatService.getChatRooms()));
                        
                        // ★ [수정] 변수명 충돌 해결! 'room' -> 'privateRoom'
                        ChatRoom privateRoom = chatService.getChatRoom(pRoomName);
                        
                        try { 
                            PrintWriter w = new PrintWriter(socket.getOutputStream()); 
                            // 여기서 privateRoom 변수 사용
                            w.println(new CreateChatRoomResponse(privateRoom, req.getRequesterId())); 
                            w.flush(); 
                        } catch(Exception e) {}
                        
                        User target = chatService.getUser(req.getTargetId());
                        if (target != null && target.getSocket() != null) {
                            try { 
                                PrintWriter w = new PrintWriter(target.getSocket().getOutputStream()); 
                                w.println(new ChatRoomListResponse(chatService.getChatRooms())); 
                                w.flush(); 
                            } catch(Exception e) {}
                        }
                    } else {
                        out.println(DtoType.MESSAGE + ":Lobby:System:1:1 채팅방 생성 실패"); 
                    }
                    break;
        }
    }

    private void sendMessage(DTO dto) {
        DtoType type = dto.getType();
        PrintWriter sender = null;

        // [중요] 방 목록 갱신은 전체 방송
        if (type == DtoType.CHAT_ROOM_LIST) {
            ChatRoomListResponse listRes = (ChatRoomListResponse) dto;
            synchronized (Application.sockets) {
                for (Socket s : Application.sockets) {
                    try {
                        sender = new PrintWriter(s.getOutputStream());
                        sender.println(listRes);
                        sender.flush();
                    } catch (Exception e) {}
                }
            }
            return;
        }

        // 일반 메시지 처리 (해당 방 인원에게만)
        switch (type) {
            case MESSAGE:
                MessageResponse msgRes = (MessageResponse) dto;
                ChatRoom room = chatService.getChatRoom(msgRes.getChatRoomName());
                if (room != null) {
                    synchronized (room.getUsers()) {
                        for (User u : room.getUsers()) {
                            if (u.getSocket() != null) {
                                try {
                                    sender = new PrintWriter(u.getSocket().getOutputStream());
                                    sender.println(msgRes);
                                    sender.flush();
                                } catch (Exception e) {}
                            }
                        }
                    }
                }
                break;

            case IMAGE_CHAT:
                ImageMessageResponse imgRes = (ImageMessageResponse) dto;
                ChatRoom iRoom = chatService.getChatRoom(imgRes.getChatRoomName());
                if (iRoom != null) {
                    synchronized (iRoom.getUsers()) {
                        for (User u : iRoom.getUsers()) {
                            if (u.getSocket() != null) {
                                try {
                                    sender = new PrintWriter(u.getSocket().getOutputStream());
                                    sender.println(imgRes);
                                    sender.flush();
                                } catch (Exception e) {}
                            }
                        }
                    }
                }
                break;

            case USER_LIST:
                UserListResponse uRes = (UserListResponse) dto;
                List<User> targets;
                if (uRes.getChatRoomName().equals(ChatDao.LOBBY_CHAT_NAME)) targets = chatService.getUsers();
                else {
                    ChatRoom r = chatService.getChatRoom(uRes.getChatRoomName());
                    targets = (r != null) ? r.getUsers() : null;
                }
                if (targets != null) {
                    synchronized (targets) {
                        for (User u : targets) {
                            if (u.getSocket() != null) {
                                try {
                                    sender = new PrintWriter(u.getSocket().getOutputStream());
                                    sender.println(uRes);
                                    sender.flush();
                                } catch (Exception e) {}
                            }
                        }
                    }
                }
                break;

            // [기타] 개인에게 보내는 응답들
            case INIT: case ALL_PROFILES_RESPONSE: case PAST_LOGS: case LOGIN_FAIL:
            case ALL_LOGS_RESPONSE: case SEARCH_PROFILES_RESPONSE:
                try {
                    sender = new PrintWriter(socket.getOutputStream());
                    sender.println(dto);
                    sender.flush();
                } catch (Exception e) {}
                break;
        }
    }
}