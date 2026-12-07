package app;

import domain.ChatRoom;
import domain.User;
import network.MessageReceiver;
import network.MessageSender;
import view.frame.AdminFrame;
import view.frame.LobbyFrame;
import view.frame.LoginFrame;
import view.frame.RegisterFrame; // [추가] 임포트 필수
import view.panel.ChatPanel;
import view.panel.ChatRoomUserListPanel;

import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Application {

    public static Socket socket;
    public static MessageSender sender;
    public static MessageReceiver receiver;

    // --- 프레임(화면) 변수들 ---
    public static LobbyFrame lobbyFrame;
    public static LoginFrame loginFrame;
    public static AdminFrame adminFrame;
    
    // ★ [추가] 이 변수가 있어야 MessageReceiver에서 회원가입 창을 닫을 수 있습니다.
    public static RegisterFrame registerFrame; 

    // 관리자 모드 로그인 시도 여부 플래그
    public static boolean isAdminLogin = false;

    // --- 데이터 변수들 ---
    public static User me;
    public static List<User> users = new ArrayList<>();
    public static List<ChatRoom> chatRooms = new ArrayList<>();
    
    // 패널 관리 맵
    public static Map<String, ChatPanel> chatPanelMap = new HashMap<>();
    public static Map<String, ChatRoomUserListPanel> chatRoomUserListPanelMap = new HashMap<>();

    public static final String LOBBY_CHAT_NAME = "Lobby";

    public Application() {
        try {
            // 포트 번호가 서버랑 맞는지 확인하세요 (보통 5001, 9000, 9090 중 하나)
            socket = new Socket("127.0.0.1", 9000); 
            System.out.println("connect success to chat server");

            sender = new MessageSender(socket);

            lobbyFrame = new LobbyFrame();
            chatPanelMap.put(LOBBY_CHAT_NAME, lobbyFrame.getChatPanel());
            chatRoomUserListPanelMap.put(LOBBY_CHAT_NAME, lobbyFrame.getChatRoomUserListPanel());

            receiver = new MessageReceiver(socket);
            receiver.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        new Application();
    }
}