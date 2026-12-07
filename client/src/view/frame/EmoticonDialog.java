package view.frame;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public class EmoticonDialog extends JDialog {

    /**
     * @param parent 부모 프레임 (위치 잡기용)
     * @param onSelect 이미지가 선택되었을 때 실행할 동작 (콜백 함수)
     */
    public EmoticonDialog(Window parent, Consumer<File> onSelect) {
        super(parent, "이모티콘 선택", ModalityType.MODELESS); // 모달리스로 설정 (채팅창과 동시 사용 가능)
        setLayout(new BorderLayout());
        
        // 이모티콘이 들어갈 그리드 패널 (가로 4칸)
        JPanel gridPanel = new JPanel(new GridLayout(0, 4, 5, 5));
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // "emoticons" 폴더에서 파일 읽어오기 (프로젝트 최상위 폴더 기준)
        File dir = new File("emoticons");
        
        // 폴더가 없으면 생성
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 이미지 파일만 필터링 (png, jpg, gif)
        File[] files = dir.listFiles((d, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".gif");
        });

        if (files != null && files.length > 0) {
            for (File f : files) {
                // 이미지 로드 및 리사이징 (50x50 아이콘)
                ImageIcon originalIcon = new ImageIcon(f.getAbsolutePath());
                Image img = originalIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(img);
                
                JButton btn = new JButton(icon);
                btn.setPreferredSize(new Dimension(60, 60));
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                btn.setFocusPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                
                // 클릭 시 콜백 함수 실행 (ChatPanel로 파일 전달) 후 창 닫기
                btn.addActionListener(e -> {
                    onSelect.accept(f);
                    dispose();
                });
                gridPanel.add(btn);
            }
        } else {
            JLabel label = new JLabel("<html><center>이미지 없음<br><font size='2'>emoticons 폴더에<br>이미지를 넣어주세요</font></center></html>");
            label.setHorizontalAlignment(SwingConstants.CENTER);
            gridPanel.add(label);
        }

        add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        
        setSize(350, 400);
        setLocationRelativeTo(parent);
    }
}