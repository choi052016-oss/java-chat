package network;

import app.Application;
import domain.ChatRoom;
import dto.response.*;
import dto.type.DtoType;
import view.frame.LobbyFrame;
import view.frame.ChatFrame; 
import domain.LogEntry;
import javax.swing.JOptionPane; 
import javax.swing.SwingUtilities; 
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.List;
import view.frame.RegisterFrame;

public class MessageReceiver extends Thread {

    Socket socket;
 
    public MessageReceiver(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        super.run();
        try {
            while (true) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String str = reader.readLine();
                if (str == null) {
                    try { socket.close(); } catch(Exception e) {}
                    System.out.println("disconnect");
                    System.exit(1);
                }
                
                String[] token = str.split(":", 2);
                DtoType type = DtoType.valueOf(token[0]);
                String message = (token.length > 1) ? token[1] : ""; 
                processReceivedMessage(type, message);
            }
        } catch (Exception e) {
            try { socket.close(); } catch (IOException ex) {}
            e.printStackTrace();
        }
    }

    private void processReceivedMessage(DtoType type, String message) {
        
        switch (type) {
            case INIT:
                InitResponse initRes = new InitResponse(message);
                Application.me = initRes.getMe(); 
                Application.chatRooms = initRes.getChatRooms();
                Application.users = initRes.getUsers();

                SwingUtilities.invokeLater(() -> {
                    if(Application.me != null) {
                        System.out.println("로그인 성공! ID: " + Application.me.getId());
                        if (Application.loginFrame != null) Application.loginFrame.dispose();
                        
                        if (Application.isAdminLogin) {
                            if ("ADMIN".equals(Application.me.getRole())) new view.frame.AdminFrame(); 
                            else {
                                JOptionPane.showMessageDialog(null, "관리자 계정이 아닙니다.", "접근 거부", JOptionPane.ERROR_MESSAGE);
                                System.exit(0); 
                            }
                        } else {
                            Application.lobbyFrame.refreshMyProfile();
                            LobbyFrame.chatRoomUserListPanel.paintChatUsers(Application.users); 
                            LobbyFrame.chatRoomListPanel.paintChatRoomList();
                            Application.lobbyFrame.setVisible(true);
                        }
                    } else {
                        if (Application.loginFrame != null) Application.loginFrame.notifyLoginFailed();
                    }
                });
                break;
            
            case LOGIN: break;

            case PAST_LOGS:
                PastLogsResponse pastLogsRes = new PastLogsResponse(message);
                view.panel.ChatPanel panel = Application.chatPanelMap.get(pastLogsRes.getRoomName());
                if (panel != null) {
                    SwingUtilities.invokeLater(() -> panel.addPastLogMessages(pastLogsRes.getPastLogs()));
                }
                break;

            case ALL_LOGS_RESPONSE:
                AllLogsResponse allLogsRes = new AllLogsResponse(message);
                SwingUtilities.invokeLater(() -> {
                    if (Application.adminFrame != null) Application.adminFrame.populateLogs(allLogsRes.getAllLogs());
                });
                break;
                
            case ALL_PROFILES_RESPONSE:
            case SEARCH_PROFILES_RESPONSE:
                AllProfilesResponse allProfilesRes = new AllProfilesResponse(message);
                SwingUtilities.invokeLater(() -> {
                    if (Application.adminFrame != null) Application.adminFrame.populateUsers(allProfilesRes.getProfiles());
                });
                break;

            case MESSAGE:
                MessageResponse messageRes = new MessageResponse(message);
                if (Application.chatPanelMap.containsKey(messageRes.getChatRoomName())) {
                    Application.chatPanelMap.get(messageRes.getChatRoomName()).addMessage(messageRes.getMessageType(), messageRes.getUserName(), messageRes.getMessage());
                }
                break;
                
             // MessageReceiver.java 내부

                // [피드백1] 아이디 확인 결과
                case ID_CHECK_SUCCESS:
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "사용 가능한 아이디입니다!", "성공", JOptionPane.INFORMATION_MESSAGE);
                        if(Application.registerFrame != null) Application.registerFrame.isIdChecked = true;
                    });
                    break;
                case ID_CHECK_FAIL:
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, "이미 사용 중인 아이디입니다.", "중복", JOptionPane.WARNING_MESSAGE));
                    break;

                // [피드백3] 닉네임 확인 결과 (강제종료 없음, 팝업만 뜸)
                case NICKNAME_CHECK_SUCCESS:
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "사용 가능한 닉네임입니다!", "성공", JOptionPane.INFORMATION_MESSAGE);
                        if(Application.registerFrame != null) Application.registerFrame.isNicknameChecked = true;
                    });
                    break;
                case NICKNAME_CHECK_FAIL:
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, "이미 사용 중인 닉네임입니다.", "중복", JOptionPane.WARNING_MESSAGE));
                    break;

            case SEARCH_RESULT:
                System.out.println("▶ [Client] 서버로부터 검색 결과 응답 받음!"); // [디버깅 로그]
                System.out.println("   -> 내용: " + message); // [디버깅 로그] (내용이 비어있으면 파싱 문제)

                try {
                    SearchResultResponse searchRes = new SearchResultResponse(message);
                    List<LogEntry> results = searchRes.getSearchLogs();
                    
                    System.out.println("   -> 파싱된 결과 개수: " + (results != null ? results.size() : "null")); // [디버깅 로그]

                    SwingUtilities.invokeLater(() -> {
                        if (Application.chatPanelMap.containsKey(searchRes.getRoomName())) {
                            System.out.println("▶ [Client] 결과창 띄우기 시도..."); // [디버깅 로그]
                            new view.frame.SearchResultDialog(
                                null, 
                                "검색 결과", 
                                results
                            ).setVisible(true);
                        } else {
                            System.out.println("❌ [Client] 현재 열린 방이 아니라서 창을 안 띄움. (방이름 불일치)");
                        }
                    });
                } catch (Exception e) {
                    System.out.println("❌ [Client] 결과 처리 중 에러:");
                    e.printStackTrace();
                }
                break;
                
            case CREATE_CHAT:
                CreateChatRoomResponse createChatRoomResponse = new CreateChatRoomResponse(message);
                String chatRoomName = createChatRoomResponse.getName();
                String creatorUserId = createChatRoomResponse.getUserId();
                
                // [수정] 서버에서 받은 정보로 ChatRoom 객체를 정확히 생성
                // (CreateChatRoomResponse에 필요한 정보들이 다 있어야 함)
                boolean isAnon = createChatRoomResponse.isAnonymous();
                String region = createChatRoomResponse.getRegion();
                String category = createChatRoomResponse.getCategory();
                int roomType = createChatRoomResponse.getRoomType(); // [추가]
                
                // 5개 파라미터 생성자 사용
                ChatRoom newChatRoom = new ChatRoom(chatRoomName, isAnon, region, category, roomType);
                
                Application.chatRooms.add(newChatRoom);
                LobbyFrame.chatRoomListPanel.paintChatRoomList(); // 리스트 갱신
                
                // 내가 방을 만든 사람(혹은 초대받은 사람)이면 자동으로 채팅방 창 띄우기
                if (creatorUserId != null && creatorUserId.equals(Application.me.getId())) {
                    SwingUtilities.invokeLater(() -> {
                        view.frame.ChatFrame chatFrame = new view.frame.ChatFrame(chatRoomName);
                        Application.chatPanelMap.put(chatRoomName, chatFrame.getChatPanel()); 
                        Application.chatRoomUserListPanelMap.put(chatRoomName, chatFrame.getChatRoomUserListPanel());
                    });
                }
                break;

            case USER_LIST:
                UserListResponse userListRes = new UserListResponse(message);
                List<domain.User> newUsers = userListRes.getUsers(); // 패키지명 명시 (domain.User)
                String roomName = userListRes.getChatRoomName();

                if ("Lobby".equals(roomName)) { // 상수로 비교 권장
                    Application.users = newUsers;
                }

                try { Thread.sleep(100); } catch (InterruptedException e) { }
                view.panel.ChatRoomUserListPanel userListPanel = Application.chatRoomUserListPanelMap.get(roomName);
                if (userListPanel != null) {
                    SwingUtilities.invokeLater(() -> userListPanel.paintChatUsers(newUsers));
                }
                break;

            case CHAT_ROOM_LIST:
                ChatRoomListResponse chatRoomListRes = new ChatRoomListResponse(message);
                Application.chatRooms = chatRoomListRes.getChatRooms();
                LobbyFrame.chatRoomListPanel.paintChatRoomList();
                break;
                
            case LOGIN_FAIL:
                SwingUtilities.invokeLater(() -> {
                    javax.swing.JOptionPane.showMessageDialog(null, message, "로그인 실패", javax.swing.JOptionPane.ERROR_MESSAGE);
                    if (Application.loginFrame != null) Application.loginFrame.resetUI();
                });
                break;
                
            case IMAGE_CHAT:
                ImageMessageResponse imgRes = new ImageMessageResponse(message);
                view.panel.ChatPanel imgChatPanel = Application.chatPanelMap.get(imgRes.getChatRoomName());
                if (imgChatPanel != null) {
                    imgChatPanel.addImageMessage(imgRes.getSenderId(), imgRes.getBase64Image());
                }
                break;
        }
    }
}