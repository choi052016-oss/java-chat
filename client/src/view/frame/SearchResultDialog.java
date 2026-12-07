package view.frame;

import domain.LogEntry;
import dto.type.MessageType;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class SearchResultDialog extends JDialog {

    public SearchResultDialog(JFrame parent, String keyword, List<LogEntry> logs) {
        super(parent, "검색 결과: " + keyword, false); // false = 이 창 켜두고 뒤에 채팅 가능
        setSize(400, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 상단 제목
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(245, 245, 245));
        JLabel titleLabel = new JLabel("'" + keyword + "' 검색 결과 (" + logs.size() + "건)");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        titleLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);

        // 중앙 내용 (스크롤)
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        if (logs.isEmpty()) {
            JLabel noData = new JLabel("검색 결과가 없습니다.");
            noData.setAlignmentX(Component.CENTER_ALIGNMENT);
            noData.setBorder(new EmptyBorder(20, 0, 0, 0));
            contentPanel.add(noData);
        } else {
            for (LogEntry log : logs) {
                // 각 메시지 패널
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(Color.WHITE);
                row.setBorder(new EmptyBorder(5, 10, 5, 10));
                
                // 보낸 사람 + 시간
                JLabel nameLabel = new JLabel(log.getUserName() + "  " + log.getSentAt());
                nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
                nameLabel.setForeground(Color.GRAY);
                
                // 메시지 내용
                JLabel msgLabel;
                if (log.getMessageType() == MessageType.IMAGE) {
                    msgLabel = new JLabel("[사진]");
                    msgLabel.setForeground(Color.BLUE);
                } else {
                    // 검색어 강조 (HTML 사용)
                    String highlightMsg = log.getMessage().replace(keyword, "<span style='background-color:yellow;'>" + keyword + "</span>");
                    msgLabel = new JLabel("<html>" + highlightMsg + "</html>");
                }
                msgLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
                
                row.add(nameLabel, BorderLayout.NORTH);
                row.add(msgLabel, BorderLayout.CENTER);
                row.add(new JSeparator(), BorderLayout.SOUTH);
                
                contentPanel.add(row);
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
        
        // 하단 닫기 버튼
        JButton closeBtn = new JButton("닫기");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);
        bottom.add(closeBtn);
        add(bottom, BorderLayout.SOUTH);
    }
}