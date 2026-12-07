package view.frame;

import app.Application;
import dto.request.CreateChatRoomRequest;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CreateChatFrame extends JFrame {

    CreateChatFrame frame;
    
    JLabel chatNameLabel = new JLabel("방 제목");
    JTextField chatNameTextF = new JTextField();
    
    // [추가] 지역 선택
    JLabel regionLabel = new JLabel("지역");
    String[] regions = {"전체", "서울", "경기", "인천", "강원", "충청", "전라", "경상", "제주"};
    JComboBox<String> regionCombo = new JComboBox<>(regions);
    
    // [추가] 카테고리 선택
    JLabel categoryLabel = new JLabel("관심사");
    String[] categories = {"기타", "운동", "스터디", "게임", "음식", "여행", "음악", "수다"};
    JComboBox<String> categoryCombo = new JComboBox<>(categories);

    // 익명 체크박스
    JCheckBox anonymousCheck = new JCheckBox("익명 채팅방 (프로필 비공개)");
    
    JButton okBtn = new JButton("확인");
    JButton cancelBtn = new JButton("취소");

    public CreateChatFrame() {
        super("새로운 채팅방 만들기");
        setLayout(null);
        frame = this;

        // 1. 방 제목
        chatNameLabel.setBounds(40, 30, 80, 30);
        add(chatNameLabel);

        chatNameTextF.setBounds(120, 30, 320, 30);
        add(chatNameTextF);
        
        // 2. 지역
        regionLabel.setBounds(40, 80, 80, 30);
        add(regionLabel);
        
        regionCombo.setBounds(120, 80, 130, 30);
        regionCombo.setBackground(Color.WHITE);
        add(regionCombo);
        
        // 3. 카테고리
        categoryLabel.setBounds(270, 80, 60, 30);
        add(categoryLabel);
        
        categoryCombo.setBounds(330, 80, 110, 30);
        categoryCombo.setBackground(Color.WHITE);
        add(categoryCombo);
        
        // 4. 익명 체크
        anonymousCheck.setBounds(120, 130, 250, 30);
        anonymousCheck.setFocusPainted(false);
        add(anonymousCheck);

        // 5. 버튼
        okBtn.setBounds(100, 190, 120, 40);
        okBtn.addActionListener(new OkBtnActionListener());
        add(okBtn);

        cancelBtn.setBounds(260, 190, 120, 40);
        cancelBtn.addActionListener(new CancelBtnActionListener());
        add(cancelBtn);

        setSize(500, 300); 
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(false);
    }

    class OkBtnActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String chatRoomName = chatNameTextF.getText().trim();
            if (chatRoomName.isEmpty()) {
                JOptionPane.showMessageDialog(null, "채팅방 이름을 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // [수정] 선택값 가져오기
            String selectedRegion = (String) regionCombo.getSelectedItem();
            String selectedCategory = (String) categoryCombo.getSelectedItem();
            boolean isAnon = anonymousCheck.isSelected();

            // [수정] 5개 파라미터 전송
            Application.sender.sendMessage(new CreateChatRoomRequest(
                chatRoomName, 
                Application.me.getId(), 
                isAnon, 
                selectedRegion, 
                selectedCategory
            ));
            
            // 초기화
            chatNameTextF.setText("");
            regionCombo.setSelectedIndex(0);
            categoryCombo.setSelectedIndex(0);
            anonymousCheck.setSelected(false);
            frame.setVisible(false); 
        }
    }

    class CancelBtnActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            frame.setVisible(false);
        }
    }
}