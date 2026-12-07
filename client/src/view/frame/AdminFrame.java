package view.frame;

import app.Application;
import domain.ChatRoom;
import domain.LogEntry;
import domain.User;
import domain.ProfileInfo;
import dto.request.BasicRequest; // [필수] BasicRequest 사용
import dto.request.DeleteChatRoomRequest;
import dto.request.DeleteLogRequest;
import dto.request.KickUserRequest;
import dto.request.SearchProfilesRequest;
import dto.type.DtoType;
import dto.type.MessageType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminFrame extends JFrame {

    // --- UI 디자인 상수 (다크 모드) ---
    Color darkBg = new Color(30, 30, 30);
    Color lightFg = Color.WHITE;
    Color fieldBg = new Color(45, 45, 45);
    Color borderColor = new Color(80, 80, 80);
    Color panelBg = new Color(35, 35, 35);
    Color redColor = new Color(192, 57, 43);
    Color greenColor = new Color(39, 174, 96);
    Color blueColor = new Color(41, 128, 185);

    JTabbedPane tabbedPane;

    // [탭 1] 회원 관리
    JPanel userPanel;
    JComboBox<String> userSearchCombo;
    JTextField userSearchField;
    JButton userSearchButton, userRefreshButton, kickUserBtn;
    JTable userTable;
    DefaultTableModel userModel;

    // [탭 2] 채팅 로그
    JPanel logPanel;
    JTable logTable;
    DefaultTableModel logModel;
    JButton loadLogsBtn, deleteLogBtn;
    
    // [탭 3] 채팅방 관리 (추가됨)
    JPanel roomPanel;
    JList<String> roomList;
    DefaultListModel<String> roomListModel;
    JButton refreshRoomBtn, deleteRoomBtn;

    public AdminFrame() {
        Application.adminFrame = this;
        
        setTitle("GAGA CHAT - 관리자 패널 (Admin Mode)");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        // setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // 앱 안 꺼지게 하려면 이것 사용
        getContentPane().setBackground(darkBg);

        initUI();

        setVisible(true);
        refreshAllData();
    }
    
    private void refreshAllData() {
        // [수정] BasicRequest 사용
        Application.sender.sendMessage(new BasicRequest(DtoType.GET_ALL_PROFILES));
        Application.sender.sendMessage(new BasicRequest(DtoType.GET_ALL_LOGS));
        Application.sender.sendMessage(new BasicRequest(DtoType.CHAT_ROOM_LIST));
    }

    private void initUI() {
        tabbedPane = new JTabbedPane();
        styleDarkTabbedPane(tabbedPane);

        userPanel = buildUserPanel();
        tabbedPane.addTab("  회원 관리  ", userPanel);

        logPanel = buildLogPanel();
        tabbedPane.addTab("  채팅 로그  ", logPanel);
        
        // [추가] 탭 3: 채팅방 관리
        roomPanel = buildRoomPanel();
        tabbedPane.addTab("  채팅방 관리  ", roomPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ====================================================================================
    // [탭 1] 회원 관리 패널
    // ====================================================================================
    private JPanel buildUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        styleDarkPanel(panel);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 상단 검색바
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        styleDarkPanel(searchBar);

        userSearchCombo = new JComboBox<>(new String[]{"아이디", "닉네임"});
        styleDarkComboBox(userSearchCombo);
        userSearchField = new JTextField(20);
        styleDarkTextField(userSearchField);
        userSearchButton = new JButton("검색");
        styleDarkButton(userSearchButton, blueColor);
        userRefreshButton = new JButton("전체 조회");
        styleDarkButton(userRefreshButton, greenColor);

        searchBar.add(userSearchCombo);
        searchBar.add(userSearchField);
        searchBar.add(userSearchButton);
        searchBar.add(userRefreshButton);
        panel.add(searchBar, BorderLayout.NORTH);

        // 중앙 테이블
        String[] colNames = {"ID", "닉네임", "이름", "성별", "생일", "전화번호", "주소", "권한"};
        userModel = new DefaultTableModel(colNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        userTable = new JTable(userModel);
        styleDarkTable(userTable);
        JScrollPane scrollPane = new JScrollPane(userTable);
        styleDarkScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 하단 기능 버튼
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        styleDarkPanel(bottomPanel);
        kickUserBtn = new JButton("선택한 사용자 강제 퇴장");
        styleDarkButton(kickUserBtn, redColor);
        bottomPanel.add(kickUserBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // 이벤트 연결
        userRefreshButton.addActionListener(e -> Application.sender.sendMessage(new BasicRequest(DtoType.GET_ALL_PROFILES)));
        userSearchButton.addActionListener(e -> {
            String keyword = userSearchField.getText().trim();
            if(!keyword.isEmpty()) Application.sender.sendMessage(new SearchProfilesRequest(keyword));
        });
        kickUserBtn.addActionListener(e -> handleKickUser());

        return panel;
    }

    // ====================================================================================
    // [탭 2] 채팅 로그 패널
    // ====================================================================================
    private JPanel buildLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        styleDarkPanel(panel);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 상단 버튼
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        styleDarkPanel(topPanel);
        loadLogsBtn = new JButton("전체 로그 새로고침");
        styleDarkButton(loadLogsBtn, greenColor);
        deleteLogBtn = new JButton("선택한 로그 삭제");
        styleDarkButton(deleteLogBtn, redColor);
        topPanel.add(loadLogsBtn);
        topPanel.add(deleteLogBtn);
        panel.add(topPanel, BorderLayout.NORTH);

        // 로그 테이블
        String[] logCols = {"Log ID", "시간", "방 이름", "보낸 사람", "타입", "메시지"};
        logModel = new DefaultTableModel(logCols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        logTable = new JTable(logModel);
        styleDarkTable(logTable);
        
        logTable.getColumnModel().getColumn(0).setMaxWidth(60);  
        logTable.getColumnModel().getColumn(1).setMinWidth(130); 
        logTable.getColumnModel().getColumn(4).setMaxWidth(60);  
        logTable.getColumnModel().getColumn(5).setMinWidth(300);

        JScrollPane scrollPane = new JScrollPane(logTable);
        styleDarkScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 이벤트 연결
        loadLogsBtn.addActionListener(e -> Application.sender.sendMessage(new BasicRequest(DtoType.GET_ALL_LOGS)));
        deleteLogBtn.addActionListener(e -> handleDeleteLog());

        return panel;
    }
    
    // ====================================================================================
    // [탭 3] 채팅방 관리 패널 (추가됨)
    // ====================================================================================
    private JPanel buildRoomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        styleDarkPanel(panel);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // 안내 문구
        JLabel guideLabel = new JLabel("※ 채팅방을 선택하고 삭제하면 강제 종료됩니다.");
        guideLabel.setForeground(Color.GRAY);
        guideLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(guideLabel, BorderLayout.NORTH);
        
        // 방 목록 리스트
        roomListModel = new DefaultListModel<>();
        roomList = new JList<>(roomListModel);
        roomList.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        roomList.setBackground(fieldBg);
        roomList.setForeground(lightFg);
        roomList.setSelectionBackground(blueColor);
        roomList.setSelectionForeground(Color.WHITE);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        refreshRoomList(); // 초기 로딩
        
        JScrollPane scrollPane = new JScrollPane(roomList);
        styleDarkScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 하단 버튼들
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        styleDarkPanel(bottomPanel);
        
        refreshRoomBtn = new JButton("목록 갱신");
        styleDarkButton(refreshRoomBtn, greenColor);
        
        deleteRoomBtn = new JButton("채팅방 강제 종료");
        styleDarkButton(deleteRoomBtn, redColor);
        
        bottomPanel.add(refreshRoomBtn);
        bottomPanel.add(deleteRoomBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        // 이벤트
        refreshRoomBtn.addActionListener(e -> refreshRoomList());
        deleteRoomBtn.addActionListener(e -> handleDeleteRoom());
        
        return panel;
    }

    // ====================================================================================
    // [기능] 데이터 처리 메서드
    // ====================================================================================
    
    public void populateUsers(List<ProfileInfo> profiles) {
        SwingUtilities.invokeLater(() -> {
            userModel.setRowCount(0);
            for (ProfileInfo p : profiles) {
                userModel.addRow(new Object[]{
                    p.getId(), p.getNickname(), p.getName(), p.getSex(),
                    p.getBirthday(), p.getPhoneNumber(), p.getAddress(), p.getRole()
                });
            }
        });
    }

    public void populateLogs(List<LogEntry> logs) {
        SwingUtilities.invokeLater(() -> {
            logModel.setRowCount(0);
            for (LogEntry log : logs) {
                MessageType type = log.getMessageType();
                String displayMsg = log.getMessage();
                if (type == MessageType.IMAGE) displayMsg = "[사진 데이터]"; 

                logModel.addRow(new Object[]{
                    log.getLogId(), log.getSentAt(), log.getRoomName(),
                    log.getUserName(), type, displayMsg
                });
            }
        });
    }
    
    // [방 목록 갱신]
    public void refreshRoomList() {
        SwingUtilities.invokeLater(() -> {
            roomListModel.clear();
            if (Application.chatRooms != null) {
                for (ChatRoom room : Application.chatRooms) {
                    roomListModel.addElement(room.getName());
                }
            }
        });
    }

    // [강퇴]
    private void handleKickUser() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "강퇴할 사용자를 선택하세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String targetId = (String) userModel.getValueAt(row, 0); 
        if (targetId.equals(Application.me.getId())) {
            JOptionPane.showMessageDialog(this, "자기 자신은 강퇴할 수 없습니다.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, 
            "ID [" + targetId + "] 사용자를 강제 퇴장 시키겠습니까?\n(5분간 접속 차단)", 
            "강퇴 확인", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            Application.sender.sendMessage(new KickUserRequest(targetId));
        }
    }

    // [로그 삭제]
    private void handleDeleteLog() {
        int row = logTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "삭제할 로그를 선택하세요.");
            return;
        }
        int logId = (int) logModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "로그 ID [" + logId + "] 를 영구 삭제하시겠습니까?", 
            "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Application.sender.sendMessage(new DeleteLogRequest(logId));
            logModel.removeRow(row);
        }
    }
    
    // [방 삭제]
    private void handleDeleteRoom() {
        String selectedRoom = roomList.getSelectedValue();
        if (selectedRoom == null) {
            JOptionPane.showMessageDialog(this, "삭제할 채팅방을 선택하세요.");
            return;
        }
        // 로비 보호
        if ("Lobby".equals(selectedRoom) || "전체채팅방".equals(selectedRoom)) {
            JOptionPane.showMessageDialog(this, "로비는 삭제할 수 없습니다.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, 
                "[" + selectedRoom + "] 방을 정말 삭제하시겠습니까?\n모든 대화 내용과 멤버가 사라집니다.", 
                "경고", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Application.sender.sendMessage(new DeleteChatRoomRequest(selectedRoom));
            // 목록에서 즉시 제거 (서버 응답 오기 전 시각적 처리)
            roomListModel.removeElement(selectedRoom);
        }
    }

    // ====================================================================================
    // [디자인] 다크 모드 스타일링 메서드
    // ====================================================================================
    private void styleDarkPanel(JPanel panel) {
        panel.setBackground(darkBg);
    }
    
    private void styleDarkButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    private void styleDarkTextField(JTextField field) {
        field.setBackground(fieldBg);
        field.setForeground(lightFg);
        field.setCaretColor(lightFg);
        field.setBorder(BorderFactory.createLineBorder(borderColor));
        field.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
    }
    
    private void styleDarkComboBox(JComboBox<String> box) {
        box.setBackground(fieldBg);
        box.setForeground(lightFg);
        box.setBorder(BorderFactory.createLineBorder(borderColor));
    }

    private void styleDarkTable(JTable table) {
        table.setBackground(fieldBg);
        table.setForeground(lightFg);
        table.setGridColor(borderColor);
        table.setSelectionBackground(blueColor);
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(panelBg);
        table.getTableHeader().setForeground(lightFg);
        table.getTableHeader().setBorder(BorderFactory.createLineBorder(borderColor));
        table.setRowSorter(new TableRowSorter<>(table.getModel()));
    }
    
    private void styleDarkScrollPane(JScrollPane scroll) {
        scroll.getViewport().setBackground(darkBg);
        scroll.setBorder(BorderFactory.createLineBorder(borderColor));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                this.thumbColor = new Color(100, 100, 100);
                this.trackColor = darkBg;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
        });
    }
    
    private JButton createZeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0,0));
        return b;
    }

    private void styleDarkTabbedPane(JTabbedPane tabbedPane) {
        tabbedPane.setBackground(darkBg);
        tabbedPane.setForeground(Color.GRAY);
        tabbedPane.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                shadow = darkBg;
                darkShadow = darkBg;
                lightHighlight = darkBg;
                highlight = blueColor;
            }
            @Override protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? panelBg : darkBg);
                g.fillRect(x, y, w, h);
            }
            @Override protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                g.setColor(borderColor);
                g.drawRect(0, 0, getWidth()-1, getHeight()-1);
            }
        });
    }
}