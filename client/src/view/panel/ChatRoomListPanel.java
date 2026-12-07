package view.panel;

import app.Application;
import domain.ChatRoom;
import domain.User; // [필수] User 임포트 확인
import dto.request.EnterChatRequest;
import view.frame.ChatFrame;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ChatRoomListPanel extends JPanel {

    // 필터 UI
    JComboBox<String> regionCombo;
    JComboBox<String> categoryCombo;
    JButton searchBtn;
    JButton resetBtn;

    // 리스트 UI
    JList<ChatRoom> roomList;
    DefaultListModel<ChatRoom> listModel;
    
    // 현재 필터 상태
    String currentRegion = "전체";
    String currentCategory = "전체";

    // 데이터
    String[] regions = {"전체", "서울", "경기", "인천", "강원", "충청", "전라", "경상", "제주"};
    String[] categories = {"전체", "기타", "운동", "스터디", "게임", "음식", "여행", "음악", "수다"};

    public ChatRoomListPanel(JFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // 1. 상단 필터 패널
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("채팅방 목록");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        topContainer.add(titleLabel, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        filterPanel.setBackground(Color.WHITE);
        
        regionCombo = new JComboBox<>(regions);
        categoryCombo = new JComboBox<>(categories);
        regionCombo.setBackground(Color.WHITE);
        categoryCombo.setBackground(Color.WHITE);
        
        searchBtn = new JButton("검색");
        resetBtn = new JButton("초기화");
        styleButton(searchBtn);
        styleButton(resetBtn);
        
        filterPanel.add(new JLabel("지역"));
        filterPanel.add(regionCombo);
        filterPanel.add(new JLabel("주제"));
        filterPanel.add(categoryCombo);
        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);
        
        topContainer.add(filterPanel, BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        // 2. 중앙 리스트 설정
        listModel = new DefaultListModel<>();
        roomList = new JList<>(listModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomList.setBackground(new Color(245, 245, 245)); 
        
        // 렌더러 적용
        roomList.setCellRenderer(new ChatRoomRenderer());
        roomList.setFixedCellHeight(70); 

        // 입장 이벤트
        roomList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { 
                    ChatRoom selectedRoom = roomList.getSelectedValue();
                    if (selectedRoom != null) {
                        String realName = selectedRoom.getName(); 
                        if (Application.chatPanelMap.containsKey(realName)) return;
                        
                        new ChatFrame(realName);
                        Application.sender.sendMessage(new EnterChatRequest(realName, Application.me.getId()));
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(roomList);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        // 3. 필터 버튼 이벤트
        searchBtn.addActionListener(e -> {
            currentRegion = (String) regionCombo.getSelectedItem();
            currentCategory = (String) categoryCombo.getSelectedItem();
            paintChatRoomList(); 
        });
        
        resetBtn.addActionListener(e -> {
            regionCombo.setSelectedIndex(0);
            categoryCombo.setSelectedIndex(0);
            currentRegion = "전체";
            currentCategory = "전체";
            paintChatRoomList(); 
        });
    }
    
    private void styleButton(JButton btn) {
        btn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(2, 5, 2, 5));
    }

    public void paintChatRoomList() {
        if (listModel == null) return;
        
        SwingUtilities.invokeLater(() -> {
            listModel.clear(); 
            List<ChatRoom> chatRooms = Application.chatRooms;
            String myId = (Application.me != null) ? Application.me.getId() : "";
            
            if (chatRooms != null) {
                for (ChatRoom chatRoom : chatRooms) {
                    if (chatRoom == null || chatRoom.getName() == null) continue;
                    if (chatRoom.getName().equals(Application.LOBBY_CHAT_NAME)) continue;
                    
                    // 필터링: 내 방만 보이기 (1:1)
                    if (chatRoom.getRoomType() == 1) {
                        String roomName = chatRoom.getName();
                        if (!roomName.contains("_" + myId + "_") && !roomName.endsWith("_" + myId)) {
                            continue; 
                        }
                    } else {
                        // 지역/카테고리 필터
                        if (!"전체".equals(currentRegion)) {
                            if (!currentRegion.equals(chatRoom.getRegion())) continue;
                        }
                        if (!"전체".equals(currentCategory)) {
                            if (!currentCategory.equals(chatRoom.getCategory())) continue;
                        }
                    }
                    listModel.addElement(chatRoom);
                }
            }
            roomList.revalidate();
            roomList.repaint();
        });
    }
    
    public void addChatRoomLabel(String roomName) {
        paintChatRoomList(); 
    }

    // =================================================================================
    // [내부 클래스] 렌더러 (닉네임 표시 기능 추가)
    // =================================================================================
    class ChatRoomRenderer extends JPanel implements ListCellRenderer<ChatRoom> {
        private JLabel nameLabel;
        private JLabel infoLabel;
        private JLabel iconLabel;

        public ChatRoomRenderer() {
            setLayout(new BorderLayout(15, 5));
            setOpaque(true);
            
            setBorder(new CompoundBorder(
                new EmptyBorder(5, 5, 5, 5), 
                new CompoundBorder(
                    new LineBorder(new Color(200, 200, 200), 1, true), 
                    new EmptyBorder(10, 15, 10, 15) 
                )
            ));

            iconLabel = new JLabel();
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
            add(iconLabel, BorderLayout.WEST);

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 15));
            nameLabel.setForeground(new Color(50, 50, 50));
            add(nameLabel, BorderLayout.CENTER);

            infoLabel = new JLabel();
            infoLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
            infoLabel.setForeground(Color.GRAY);
            add(infoLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends ChatRoom> list, ChatRoom room, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            String displayName = room.getName();
            String icon = "💬";
            
            // [수정] getUserSize() -> getUserCount() (DB 인원수)
            String info = room.getUserCount() + "명 참여";

            // 1:1 채팅방 처리
            if (room.getRoomType() == 1) {
                icon = "👤";
                String myId = (Application.me != null) ? Application.me.getId() : "";
                String rawName = room.getName();
                
                if (rawName.startsWith("Private_")) {
                    String body = rawName.substring(8);
                    String[] ids = body.split("_");
                    if (ids.length >= 2) {
                        // 상대방 ID 추출
                        String otherId = ids[0].equals(myId) ? ids[1] : ids[0];
                        String otherNickname = otherId; // 기본값은 ID

                        // [핵심 수정] Application.users에서 닉네임 찾기
                        if (Application.users != null) {
                            for (User u : Application.users) {
                                if (u.getId().equals(otherId)) {
                                    otherNickname = u.getName(); // 닉네임 가져오기
                                    break;
                                }
                            }
                        }
                        displayName = "🔒 " + otherNickname + "님과의 대화";
                    }
                } else {
                    displayName = "🔒 1:1 대화방";
                }
                info = "개인 채팅";
            } 
            else if (room.isAnonymous()) {
                icon = "🎭";
                displayName = "🔒 (익명) " + displayName;
                info += " | " + room.getRegion() + "/" + room.getCategory();
            } 
            else {
                info += " | " + room.getRegion() + "/" + room.getCategory();
            }

            iconLabel.setText(icon);
            nameLabel.setText(displayName);
            infoLabel.setText(info);

            if (isSelected) {
                setBackground(new Color(235, 245, 255)); 
            } else {
                setBackground(Color.WHITE); 
            }

            return this;
        }
    }
}