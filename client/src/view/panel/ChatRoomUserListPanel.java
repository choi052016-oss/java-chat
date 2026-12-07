package view.panel;

import app.Application;
import domain.User;
import dto.request.RequestPrivateChat;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ChatRoomUserListPanel extends JPanel {

    JLabel label = new JLabel("대화 상대", SwingConstants.CENTER);
    JList<User> userList;
    DefaultListModel<User> listModel;
    String panelName;
    
    JPopupMenu popupMenu;
    JMenuItem chatItem;

    public ChatRoomUserListPanel(JFrame frame) {
        this.panelName = (frame instanceof view.frame.LobbyFrame) ? "Lobby" : "ChatRoom";
        
        setLayout(new BorderLayout(0, 5)); 
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); 

        label.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        if ("Lobby".equals(panelName)) label.setText("친구 목록");
        add(label, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        userList = new JList<>(listModel);
        userList.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 렌더러
        userList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User) {
                    User u = (User) value;
                    String status = u.isOnline() ? "#00CC00" : "#CCCCCC"; 
                    String nameColor = u.isOnline() ? "black" : "gray";
                    String html = String.format("<html><font color='%s'>●</font> <font color='%s'>%s</font></html>", status, nameColor, u.getName());
                    label.setText(html);
                }
                return label;
            }
        });
        
        initPopupMenu();

        // [핵심] 마우스 이벤트: 로비에서 더블 클릭 또는 우클릭 시 1:1 대화
        if ("Lobby".equals(panelName)) {
            userList.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        requestPrivateChat();
                    }
                    if (SwingUtilities.isRightMouseButton(e)) {
                        int row = userList.locationToIndex(e.getPoint());
                        userList.setSelectedIndex(row);
                        if (userList.getSelectedValue() != null) {
                            popupMenu.show(userList, e.getX(), e.getY());
                        }
                    }
                }
            });
        }
        
        JScrollPane scrPane = new JScrollPane(userList);
        add(scrPane, BorderLayout.CENTER);
    }
    
    private void initPopupMenu() {
        popupMenu = new JPopupMenu();
        chatItem = new JMenuItem("1:1 대화하기");
        chatItem.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        chatItem.addActionListener(e -> requestPrivateChat());
        popupMenu.add(chatItem);
    }

    // [기능] 1:1 대화 요청 전송
    private void requestPrivateChat() {
        User selected = userList.getSelectedValue();
        if (selected == null) return;

        String myId = Application.me.getId();
        String targetId = selected.getId();
        
        if (myId.equals(targetId)) return;

        // 이미 열려있는 방인지 확인
        String privateRoomName1 = "Private_" + myId + "_" + targetId;
        String privateRoomName2 = "Private_" + targetId + "_" + myId;
        
        if (Application.chatPanelMap.containsKey(privateRoomName1) || 
            Application.chatPanelMap.containsKey(privateRoomName2)) {
            // (이미 열려있으면 알림)
            JOptionPane.showMessageDialog(this, "이미 대화방이 열려있습니다.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        System.out.println("[Client] 1:1 대화 요청: " + targetId);
        Application.sender.sendMessage(new RequestPrivateChat(myId, targetId));
    }

    public void paintChatUsers(List<User> chatUsers) {
        listModel.removeAllElements();
        if (chatUsers != null) {
            String myId = (Application.me != null) ? Application.me.getId() : "";
            for (User user : chatUsers) {
                if (user.getId().equals(myId)) continue; // 나는 제외
                listModel.addElement(user);
            }
        }
        userList.revalidate();
        userList.repaint();
    }
    
    public User getSelectedUser() { return userList.getSelectedValue(); }
}