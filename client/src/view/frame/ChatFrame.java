package view.frame;

import view.panel.ChatPanel;
import view.panel.ChatRoomUserListPanel;

import javax.swing.*;
import java.awt.BorderLayout; 
import java.awt.Dimension;    
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

public class ChatFrame extends JFrame implements WindowListener {

    String chatRoomName;
    ChatPanel chatPanel;
    ChatRoomUserListPanel chatRoomUserListPanel;

    public ChatFrame(String chatRoomName) {
        super(chatRoomName);

        setLayout(new BorderLayout(0, 0)); 
        
        // [수정] 창 크기 1.5배 확대 (380x600 -> 570x900)
        setSize(570, 900); 

        this.chatRoomName = chatRoomName;

        // 패널 생성
        chatPanel = new ChatPanel(this, chatRoomName);
        chatRoomUserListPanel = new ChatRoomUserListPanel(this);
        
        // 생성 즉시 Map 등록 (타이밍 이슈 방지)
        app.Application.chatPanelMap.put(chatRoomName, chatPanel);
        app.Application.chatRoomUserListPanelMap.put(chatRoomName, chatRoomUserListPanel);

        // 화면 배치
        add(chatPanel, BorderLayout.CENTER); 
        
        addWindowListener(this);
        setLocationRelativeTo(null); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 

        setVisible(true);
    }

    public ChatPanel getChatPanel() { return chatPanel; }
    public ChatRoomUserListPanel getChatRoomUserListPanel() { return chatRoomUserListPanel; }

    @Override 
    public void windowClosing(WindowEvent e) { 
        app.Application.chatPanelMap.remove(chatRoomName);
        app.Application.chatRoomUserListPanelMap.remove(chatRoomName);
    }
    
    @Override public void windowOpened(WindowEvent e) { }
    @Override public void windowClosed(WindowEvent e) { }
    @Override public void windowIconified(WindowEvent e) { }
    @Override public void windowDeiconified(WindowEvent e) { }
    @Override public void windowActivated(WindowEvent e) { }
    @Override public void windowDeactivated(WindowEvent e) { }
}