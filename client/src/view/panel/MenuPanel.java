package view.panel;

import app.Application;
import dto.request.ExitChatRequest;
import view.frame.LobbyFrame;

import javax.swing.*;
import java.awt.FlowLayout; 
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MenuPanel extends JPanel {

    String chatRoomName;

    JButton createChatBtn = new JButton("새로운 채팅방 생성");
    JButton exitBtn = new JButton("나가기");

    public MenuPanel(JFrame frame, String chatRoomName) {
        setLayout(new FlowLayout(FlowLayout.RIGHT)); // 오른쪽 정렬

        this.chatRoomName = chatRoomName;

        // [수정] '새로운 채팅방 생성' 버튼 로직
        createChatBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // [수정] 관리자 권한 체크 로직 삭제 -> 누구나 방 생성 가능
                System.out.println("chat room create btn clicked");
                
                // 방 생성 창 열기
                if (LobbyFrame.createChatFrame != null) {
                    LobbyFrame.createChatFrame.setVisible(true);
                }
            }
        });
        add(createChatBtn);
        createChatBtn.setVisible(false); 

        // '나가기' 버튼 (기존 로직 유지)
        exitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("chat room exit btn clicked");
                
                Application.chatPanelMap.remove(chatRoomName);
                Application.chatRoomUserListPanelMap.remove(chatRoomName);
                Application.sender.sendMessage(new ExitChatRequest(chatRoomName, Application.me.getId()));

                frame.dispose(); 
            }
        });
        add(exitBtn);
        exitBtn.setVisible(false); 
    }

    public void setCreateChatBtnVisible(boolean bool) {
        createChatBtn.setVisible(bool);
    }

    public void setExitBtnVisible(boolean bool) {
        exitBtn.setVisible(bool);
    }
}