package view.panel;

import app.Application;
import dto.request.*; // InviteUserRequest 포함
import dto.type.DtoType;
import dto.type.MessageType;
import domain.LogEntry;
import domain.User;
import domain.ChatRoom;
import view.frame.ChatFrame;
import view.frame.EmoticonDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.List; 
import java.util.Locale;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ChatPanel extends JPanel implements ActionListener {

    JFrame parentFrame;
    String chatRoomName;
    boolean isAnonymousRoom = false;

    JPanel chatContentPanel;
    JScrollPane scrollPane;

    JTextField msgTextF = new JTextField();
    JButton sendBtn = new JButton("전송");
    JButton btnPlus = new JButton("+"); // 하단 드로어 열기용

    JPanel drawerPanel;
    
    // 상단 버튼들
    JButton userListBtn, exitRoomBtn, searchBtn;
    JButton inviteBtn; // [추가] 초대 버튼

    SimpleDateFormat timeFormatter;

    // 디자인 상수
    private static final Color DEFAULT_MY_BUBBLE_COLOR = new Color(255, 235, 51);
    private static final Color OTHER_BUBBLE_COLOR = Color.WHITE;
    private static final Color DEFAULT_BG_COLOR = new Color(186, 206, 224);
    private static final Color ANON_BG_COLOR = new Color(220, 220, 225);
    private static final Font DEFAULT_FONT = new Font("맑은 고딕", Font.PLAIN, 12);

    private Color myBubbleColor = DEFAULT_MY_BUBBLE_COLOR;
    private Color myBackgroundColor;
    private Font myFont = DEFAULT_FONT;

    public ChatPanel(JFrame frame, String chatRoomName) {
        this.parentFrame = frame;
        this.chatRoomName = chatRoomName;

        checkIfAnonymous();

        setLayout(new BorderLayout(0, 0));
        this.myBackgroundColor = isAnonymousRoom ? ANON_BG_COLOR : DEFAULT_BG_COLOR;
        setBackground(this.myBackgroundColor);

        timeFormatter = new SimpleDateFormat("a h:mm", Locale.KOREAN);

        // 1. 상단 헤더
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(this.myBackgroundColor);
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(2, 5, 2, 5));

        if (isAnonymousRoom) {
            JLabel anonLabel = new JLabel("🔒 익명");
            anonLabel.setFont(new Font("맑은 고딕", Font.BOLD, 13));
            anonLabel.setForeground(Color.DARK_GRAY);
            topPanel.add(anonLabel, BorderLayout.WEST);
        }

        JPanel rightOptions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        rightOptions.setOpaque(false);

        // [기능 1] 검색 버튼
        searchBtn = createHeaderButton("🔍");
        searchBtn.setForeground(new Color(80, 80, 80));
        searchBtn.addActionListener(e -> performSearch());
        rightOptions.add(searchBtn);

        // [기능 2] 초대 버튼 (추가됨)
        // 익명방이 아닐 때만 초대 가능하도록 설정 (선택사항)
        if (!isAnonymousRoom) {
            inviteBtn = createHeaderButton("➕"); // 초대 아이콘
            inviteBtn.setForeground(new Color(80, 80, 80));
            inviteBtn.addActionListener(e -> performInvite()); // 초대 로직 연결
            rightOptions.add(inviteBtn);
        }

        if (!isAnonymousRoom) {
            userListBtn = createHeaderButton("≡");
            userListBtn.addActionListener(this);
            rightOptions.add(userListBtn);
        }

        exitRoomBtn = createHeaderButton("X");
        exitRoomBtn.setForeground(new Color(80, 80, 80));
        exitRoomBtn.addActionListener(this);
        rightOptions.add(exitRoomBtn);
        
        topPanel.add(rightOptions, BorderLayout.EAST);

        // 2. 채팅 내용 영역
        chatContentPanel = new JPanel();
        chatContentPanel.setLayout(new BoxLayout(chatContentPanel, BoxLayout.Y_AXIS));
        chatContentPanel.setOpaque(false);

        scrollPane = new JScrollPane(chatContentPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        // 3. 하단 입력 영역
        JPanel bottomContainer = new JPanel();
        bottomContainer.setLayout(new BoxLayout(bottomContainer, BoxLayout.Y_AXIS));
        bottomContainer.setBackground(Color.WHITE);

        JPanel inputArea = new JPanel(new BorderLayout());
        inputArea.setBackground(Color.WHITE);
        inputArea.setBorder(new EmptyBorder(5, 5, 5, 5));

        btnPlus.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        btnPlus.setForeground(Color.GRAY);
        btnPlus.setBorder(new EmptyBorder(0, 2, 0, 5));
        btnPlus.setContentAreaFilled(false);
        btnPlus.setFocusPainted(false);
        btnPlus.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPlus.addActionListener(e -> toggleDrawer());
        inputArea.add(btnPlus, BorderLayout.WEST);

        msgTextF.setFont(this.myFont);
        msgTextF.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        msgTextF.addActionListener(this);
        inputArea.add(msgTextF, BorderLayout.CENTER);

        JPanel sendBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sendBtnPanel.setBackground(Color.WHITE);
        sendBtnPanel.setBorder(new EmptyBorder(0, 5, 0, 0));

        sendBtn.setBackground(new Color(255, 235, 51));
        sendBtn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        sendBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        sendBtn.setFocusPainted(false);
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendBtn.addActionListener(this);
        sendBtnPanel.add(sendBtn);
        inputArea.add(sendBtnPanel, BorderLayout.EAST);

        createDrawerPanel();

        bottomContainer.add(inputArea);
        bottomContainer.add(drawerPanel);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    // [핵심] 초대 기능 실행 메서드
    private void performInvite() {
        String targetId = JOptionPane.showInputDialog(this, "초대할 사용자의 ID를 입력하세요:", "대화상대 초대", JOptionPane.QUESTION_MESSAGE);
        
        if (targetId != null && !targetId.trim().isEmpty()) {
            // 본인 초대 방지
            if (targetId.equals(Application.me.getId())) {
                JOptionPane.showMessageDialog(this, "자기 자신은 초대할 수 없습니다.");
                return;
            }
            
            // 서버로 초대 요청 전송
            // InviteUserRequest 객체 생성 (방이름, 초대할ID)
            Application.sender.sendMessage(new InviteUserRequest(chatRoomName, targetId.trim()));
            // (성공 여부는 서버가 처리하고 메시지로 알려줌)
        }
    }

    private void performSearch() {
        String keyword = JOptionPane.showInputDialog(this, "대화 내용을 검색하세요:", "채팅 검색", JOptionPane.QUESTION_MESSAGE);
        if (keyword != null && !keyword.trim().isEmpty()) {
            Application.sender.sendMessage(new SearchChatRequest(chatRoomName, keyword.trim()));
        }
    }

    private void checkIfAnonymous() {
        if (Application.chatRooms == null) return;
        for (ChatRoom room : Application.chatRooms) {
            if (room.getName().equals(chatRoomName)) {
                this.isAnonymousRoom = room.isAnonymous();
                break;
            }
        }
    }

    private JButton createHeaderButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("맑은 고딕", Font.BOLD, 15));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void addMessageBubble(String senderName, String msg, String time, String contentImage, boolean isMine) {
        JPanel rowPanel = new JPanel(new FlowLayout(isMine ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        rowPanel.setOpaque(false);
        rowPanel.setBorder(new EmptyBorder(1, 2, 1, 2));

        JComponent bubbleContent;

        if (contentImage != null) {
            ImageIcon imgIcon = decodeBase64ToIcon(contentImage, 180); 
            bubbleContent = new JLabel(imgIcon);
        } else {
            if (msg.length() < 20 && !msg.contains("\n")) {
                JLabel label = new JLabel(msg);
                label.setFont(this.myFont);
                label.setOpaque(true);
                label.setBackground(isMine ? this.myBubbleColor : OTHER_BUBBLE_COLOR);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                bubbleContent = label;
            } else {
                JTextArea textArea = new JTextArea(msg);
                textArea.setFont(this.myFont);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                textArea.setOpaque(true);
                textArea.setBackground(isMine ? this.myBubbleColor : OTHER_BUBBLE_COLOR);
                textArea.setBorder(new EmptyBorder(4, 8, 4, 8));

                int maxWidth = 200; 
                textArea.setSize(new Dimension(maxWidth, Short.MAX_VALUE));
                Dimension prefSize = textArea.getPreferredSize();
                if (prefSize.width > maxWidth) {
                    textArea.setColumns(15);
                }
                bubbleContent = textArea;
            }
        }

        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 9));
        timeLabel.setForeground(Color.GRAY);
        timeLabel.setBorder(new EmptyBorder(0, 4, 0, 4));

        JPanel contentWithTime = new JPanel(new BorderLayout());
        contentWithTime.setOpaque(false);

        if (isMine) {
            JPanel timePanel = new JPanel(new BorderLayout());
            timePanel.setOpaque(false);
            timePanel.add(timeLabel, BorderLayout.SOUTH);
            contentWithTime.add(timePanel, BorderLayout.WEST);
            contentWithTime.add(bubbleContent, BorderLayout.CENTER);
        } else {
            JPanel namePanel = new JPanel(new BorderLayout());
            namePanel.setOpaque(false);

            JLabel nameLabel = new JLabel(senderName);
            nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
            nameLabel.setBorder(new EmptyBorder(0, 2, 1, 0));
            namePanel.add(nameLabel, BorderLayout.NORTH);

            JPanel bubbleRow = new JPanel(new BorderLayout());
            bubbleRow.setOpaque(false);
            bubbleRow.add(bubbleContent, BorderLayout.CENTER);

            JPanel timePanel = new JPanel(new BorderLayout());
            timePanel.setOpaque(false);
            timePanel.add(timeLabel, BorderLayout.SOUTH);
            bubbleRow.add(timePanel, BorderLayout.EAST);

            namePanel.add(bubbleRow, BorderLayout.CENTER);
            contentWithTime.add(namePanel, BorderLayout.CENTER);
        }

        rowPanel.add(contentWithTime);
        rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, rowPanel.getPreferredSize().height));

        chatContentPanel.add(rowPanel);
        chatContentPanel.add(Box.createVerticalStrut(3));

        scrollToBottom();
    }

    private void addSystemMessage(String msg) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rowPanel.setOpaque(false);

        JLabel label = new JLabel(msg);
        label.setFont(new Font("맑은 고딕", Font.PLAIN, 10));
        label.setOpaque(true);
        label.setBackground(new Color(0, 0, 0, 20));
        label.setForeground(Color.DARK_GRAY);
        label.setBorder(new EmptyBorder(3, 10, 3, 10));

        rowPanel.add(label);
        rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, rowPanel.getPreferredSize().height));

        chatContentPanel.add(rowPanel);
        chatContentPanel.add(Box.createVerticalStrut(5));

        scrollToBottom();
    }

    private ImageIcon decodeBase64ToIcon(String base64, int maxWidth) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64);
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) return null;

            int w = img.getWidth();
            int h = img.getHeight();
            if (w > maxWidth) {
                float ratio = (float) maxWidth / w;
                w = maxWidth;
                h = (int) (h * ratio);
            }
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) { return null; }
    }

    private void scrollToBottom() {
        chatContentPanel.revalidate();
        chatContentPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private String getNicknameById(String userId) {
        if (isAnonymousRoom) return "익명";
        if (Application.me != null && Application.me.getId().equals(userId)) return Application.me.getName();
        for (User user : Application.users) if (user.getId().equals(userId)) return user.getName();
        return userId;
    }

    public void addPastLogMessages(List<LogEntry> pastLogs) {
        addSystemMessage("──────── 이전 대화 ────────");
        for (LogEntry log : pastLogs) {
            String userId = log.getUserName();
            String nickname = getNicknameById(userId);
            boolean isMe = (Application.me != null && userId.equals(Application.me.getId()));

            if (log.getMessageType() == MessageType.IMAGE) {
                addMessageBubble(nickname, null, log.getSentAt(), log.getMessage(), isMe);
            } else {
                addMessageBubble(nickname, log.getMessage(), log.getSentAt(), null, isMe);
            }
        }
        addSystemMessage("──────── 현재 대화 ────────");
    }

    public void addMessage(MessageType messageType, String userId, String message) {
        String time = timeFormatter.format(new Date());
        SwingUtilities.invokeLater(() -> {
            switch (messageType) {
                case ENTER: case EXIT:
                    addSystemMessage(message);
                    break;
                case CHAT:
                    String nickname = getNicknameById(userId);
                    boolean isMe = (Application.me != null && userId.equals(Application.me.getId()));
                    addMessageBubble(nickname, message, time, null, isMe);
                    break;
            }
        });
    }

    public void addImageMessage(String senderId, String base64Image) {
        String time = timeFormatter.format(new Date());
        String nickname = getNicknameById(senderId);
        boolean isMe = (Application.me != null && senderId.equals(Application.me.getId()));
        SwingUtilities.invokeLater(() -> {
            addMessageBubble(nickname, null, time, base64Image, isMe);
        });
    }

    private void createDrawerPanel() {
        drawerPanel = new JPanel(new GridLayout(1, 5, 5, 5));
        drawerPanel.setBackground(new Color(245, 245, 245));
        drawerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        drawerPanel.setVisible(false);

        drawerPanel.add(createDrawerButton("📷", "사진", e -> sendImage()));
        drawerPanel.add(createDrawerButton("😊", "이모티콘", e -> sendEmoticon()));
        drawerPanel.add(createDrawerButton("🎨", "배경색", e -> changeBackgroundColor()));
        drawerPanel.add(createDrawerButton("🌈", "말풍선", e -> changeBubbleColor()));
        drawerPanel.add(createDrawerButton("에가", "글꼴", e -> changeFont()));
    }

    private void changeBackgroundColor() {
        Color newColor = JColorChooser.showDialog(this, "배경 색상 선택", myBackgroundColor);
        if (newColor != null) {
            this.myBackgroundColor = newColor;
            setBackground(this.myBackgroundColor); 
            repaint();
            toggleDrawer();
        }
    }

    private void changeBubbleColor() {
        Color newColor = JColorChooser.showDialog(this, "말풍선 색상 선택", myBubbleColor);
        if (newColor != null) {
            this.myBubbleColor = newColor;
            updateAllBubbles();
            toggleDrawer();
        }
    }

    private void changeFont() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] fontFamilies = ge.getAvailableFontFamilyNames();

        String selectedFontName = (String) JOptionPane.showInputDialog(
                this,
                "변경할 글꼴을 선택하세요:",
                "글꼴 변경",
                JOptionPane.PLAIN_MESSAGE,
                null,
                fontFamilies,
                myFont.getFontName()
        );

        if (selectedFontName != null) {
            this.myFont = new Font(selectedFontName, myFont.getStyle(), myFont.getSize());
            msgTextF.setFont(this.myFont); 
            updateAllFonts(); 
            toggleDrawer();
        }
    }

    private void updateAllBubbles() {
        Component[] components = chatContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                changeColorRecursive((Container) comp, this.myBubbleColor);
            }
        }
        repaint();
    }

    private void updateAllFonts() {
        Component[] components = chatContentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                changeFontRecursive((Container) comp, this.myFont);
            }
        }
        revalidate();
        repaint();
    }

    private void changeColorRecursive(Container container, Color color) {
        for (Component c : container.getComponents()) {
            if (c instanceof JTextArea || (c instanceof JLabel && c.isOpaque())) {
                Color currentBg = c.getBackground();
                if (!currentBg.equals(OTHER_BUBBLE_COLOR) && !currentBg.equals(new Color(0, 0, 0, 20))) {
                    c.setBackground(color);
                }
            }
            if (c instanceof Container) {
                changeColorRecursive((Container) c, color);
            }
        }
    }

    private void changeFontRecursive(Container container, Font font) {
        for (Component c : container.getComponents()) {
            if (c instanceof JTextArea || (c instanceof JLabel && c.isOpaque() && !c.getBackground().equals(new Color(0,0,0,20)))) {
                 c.setFont(font);
            }
            if (c instanceof Container) {
                changeFontRecursive((Container) c, font);
            }
        }
    }

    private JButton createDrawerButton(String icon, String text, ActionListener action) {
        JButton btn = new JButton("<html><center><font size='4'>" + icon + "</font><br><font size='2'>" + text + "</font></center></html>");
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(new Color(220, 220, 220), 1));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    private void toggleDrawer() {
        drawerPanel.setVisible(!drawerPanel.isVisible());
        btnPlus.setText(drawerPanel.isVisible() ? "×" : "+");
        revalidate();
    }

    private void sendEmoticon() {
        Window window = SwingUtilities.getWindowAncestor(this);
        new EmoticonDialog(window, file -> sendImageFile(file)).setVisible(true);
    }

    private void sendImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("이미지 파일", "jpg", "jpeg", "png", "gif"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            sendImageFile(fileChooser.getSelectedFile());
        }
    }

    private void sendImageFile(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            if (file.length() > 5 * 1024 * 1024) {
                JOptionPane.showMessageDialog(this, "파일 크기가 너무 큽니다.", "경고", JOptionPane.WARNING_MESSAGE);
                return;
            }
            byte[] fileData = new byte[(int) file.length()];
            fis.read(fileData);
            String base64Image = Base64.getEncoder().encodeToString(fileData);

            Application.sender.sendMessage(new ImageMessageRequest(chatRoomName, Application.me.getId(), base64Image));
            toggleDrawer();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "이미지 전송 오류: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == sendBtn || source == msgTextF) {
            String message = msgTextF.getText();
            if (!message.isEmpty()) {
                Application.sender.sendMessage(new MessageRequest(MessageType.CHAT, chatRoomName, Application.me.getId(), message));
            }
            msgTextF.setText("");
            msgTextF.requestFocus();
        } else if (source == userListBtn) {
            if (parentFrame instanceof ChatFrame) {
                ChatFrame cf = (ChatFrame) parentFrame;
                Application.sender.sendMessage(new GetChatRoomUsersRequest(chatRoomName));
                JDialog dialog = new JDialog(cf, "대화 상대", false);
                dialog.setLayout(new BorderLayout());
                dialog.add(cf.getChatRoomUserListPanel(), BorderLayout.CENTER);
                dialog.setSize(250, 400);
                dialog.setLocation(cf.getX() + cf.getWidth(), cf.getY());
                dialog.setVisible(true);
            }
        } else if (source == exitRoomBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, "채팅방을 나가시겠습니까?", "나가기", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Application.chatPanelMap.remove(chatRoomName);
                Application.chatRoomUserListPanelMap.remove(chatRoomName);
                Application.sender.sendMessage(new ExitChatRequest(chatRoomName, Application.me.getId()));
                if (parentFrame != null) parentFrame.dispose();
            }
        }
    }
}