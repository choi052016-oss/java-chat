package view.frame;

import app.Application;
import domain.User;
import view.panel.ChatPanel;
import view.panel.ChatRoomListPanel;
import view.panel.ChatRoomUserListPanel;
import view.panel.MenuPanel;
import view.panel.MyProfilePanel;

import javax.swing.*;
import java.awt.BorderLayout; 
import java.awt.Dimension;    
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

public class LobbyFrame extends JFrame implements WindowListener {

    public static MyProfilePanel myProfilePanel;
    public static ChatPanel chatPanel;
    public static ChatRoomListPanel chatRoomListPanel;
    public static MenuPanel menuPanel;
    public static ChatRoomUserListPanel chatRoomUserListPanel;
    public static CreateChatFrame createChatFrame;

    public LobbyFrame() {
        super("Chat Chat");

        Application.loginFrame = new LoginFrame(this); 
        createChatFrame = new CreateChatFrame();

        setLayout(new BorderLayout()); 
        
        // [수정] 창 크기 1.5배 확대 (380x600 -> 570x900)
        setSize(570, 900); 
        setLocationRelativeTo(null); 

        // 패널 생성
        chatPanel = new ChatPanel(this, Application.LOBBY_CHAT_NAME);
        chatRoomUserListPanel = new ChatRoomUserListPanel(this);
        chatRoomListPanel = new ChatRoomListPanel(this);
        menuPanel = new MenuPanel(this, Application.LOBBY_CHAT_NAME);
        menuPanel.setCreateChatBtnVisible(true);
        
        myProfilePanel = new MyProfilePanel();

        // 탭 패널 생성
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("친구", chatRoomUserListPanel);
        tabbedPane.addTab("채팅", chatRoomListPanel);
        
        // 프레임 배치
        add(myProfilePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(menuPanel, BorderLayout.SOUTH);  
        
        menuPanel.setPreferredSize(new Dimension(0, 50));    

        this.addWindowListener(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        setVisible(false); 
    }
    
    public void refreshMyProfile() {
        if (Application.me != null) {
            myProfilePanel.updateInfo(Application.me);
        }
    }

    public ChatPanel getChatPanel() { return chatPanel; }
    public ChatRoomUserListPanel getChatRoomUserListPanel() { return chatRoomUserListPanel; }
    @Override public void windowOpened(WindowEvent e) { System.out.println("window opened"); }
    @Override public void windowClosing(WindowEvent e) { }
    @Override public void windowClosed(WindowEvent e) { System.out.println("window closed"); }
    @Override public void windowIconified(WindowEvent e) { System.out.println("window iconified"); }
    @Override public void windowDeiconified(WindowEvent e) { System.out.println("window deiconified"); }
    @Override public void windowActivated(WindowEvent e) { System.out.println("window activated"); }
    @Override public void windowDeactivated(WindowEvent e) { System.out.println("window deactivated"); }
}