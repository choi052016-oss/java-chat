package view.panel;

import domain.User;
import dto.request.ChangePasswordRequest;
import dto.request.UpdateProfileImageRequest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;

public class MyProfilePanel extends JPanel {

    private JLabel profileImageLabel;
    private JLabel nameLabel;
    private JLabel statusLabel;

    public MyProfilePanel() {
        setLayout(new BorderLayout(10, 0)); 
        setBorder(new EmptyBorder(10, 10, 10, 10)); 
        setBackground(new Color(245, 245, 245)); 

        // 1. 프로필 사진 영역
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setOpaque(false);
        imagePanel.setPreferredSize(new Dimension(60, 60));
        
        profileImageLabel = new JLabel();
        profileImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profileImageLabel.setOpaque(true);
        profileImageLabel.setBackground(Color.WHITE);
        profileImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        profileImageLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profileImageLabel.setToolTipText("클릭하여 사진 변경");
        profileImageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                changeProfileImage();
            }
        });

        imagePanel.add(profileImageLabel, BorderLayout.CENTER);
        add(imagePanel, BorderLayout.WEST);

        // 2. 텍스트 정보 영역
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false); 
        
        nameLabel = new JLabel("로딩 중...");
        nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 15));
        
        statusLabel = new JLabel(""); 
        statusLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);

        textPanel.add(nameLabel);
        textPanel.add(statusLabel);
        add(textPanel, BorderLayout.CENTER);
        
        // 3. 버튼 패널
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); 
        btnPanel.setOpaque(false);
        
        JButton changeImgBtn = new JButton("사진변경");
        styleMiniButton(changeImgBtn);
        changeImgBtn.addActionListener(e -> changeProfileImage());
        
        btnPanel.add(changeImgBtn);
        add(btnPanel, BorderLayout.EAST);
    }
    
    private void styleMiniButton(JButton btn) {
        btn.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
        btn.setMargin(new Insets(0,0,0,0));
        btn.setPreferredSize(new Dimension(60, 25));
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    }

    /**
     * [디버깅 추가] 프로필 사진 변경 로직
     */
    private void changeProfileImage() {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("이미지 파일 (jpg, png)", "jpg", "jpeg", "png", "gif");
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            // [디버깅] 파일 선택 정보 출력
            System.out.println("[Client] 파일 선택됨: " + selectedFile.getAbsolutePath());
            System.out.println("[Client] 파일 크기: " + selectedFile.length() + " bytes");

            if (selectedFile.length() > 5 * 1024 * 1024) {
                JOptionPane.showMessageDialog(this, "이미지 크기가 너무 큽니다 (5MB 이하 권장)", "경고", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 1. 파일 읽기
                byte[] imageBytes = Files.readAllBytes(selectedFile.toPath());
                System.out.println("[Client] 이미지 읽기 성공. 데이터 길이: " + imageBytes.length);

                // 2. 화면 갱신
                ImageIcon icon = new ImageIcon(imageBytes);
                Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                profileImageLabel.setIcon(new ImageIcon(img));
                profileImageLabel.setText("");
                
                // 3. 전송
                if (app.Application.me != null) {
                    app.Application.me.setProfileImage(imageBytes);
                    
                    System.out.println("[Client] 서버로 전송 시작 (ID: " + app.Application.me.getId() + ")");
                    app.Application.sender.sendMessage(new UpdateProfileImageRequest(app.Application.me.getId(), imageBytes));
                }
                
            } catch (Exception e) {
                System.out.println("[Client] ❌ 이미지 처리 중 에러 발생!");
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "이미지 변경 실패: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void updateInfo(User me) {
        if (me == null) return;

        String displayText = me.getName();
        if ("ADMIN".equals(me.getRole())) {
            displayText += " (관리자)";
            nameLabel.setForeground(new Color(255, 100, 100)); 
        } else {
            nameLabel.setForeground(Color.BLACK);
        }
        nameLabel.setText(displayText);
        statusLabel.setText("ID: " + me.getId()); 

        byte[] imageBytes = me.getProfileImage();
        if (imageBytes != null && imageBytes.length > 0) {
            try {
                ImageIcon originalIcon = new ImageIcon(imageBytes);
                Image scaledImage = originalIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                profileImageLabel.setIcon(new ImageIcon(scaledImage));
                profileImageLabel.setText(""); 
            } catch (Exception e) {
                setDefaultImage();
            }
        } else {
            setDefaultImage();
        }
        revalidate();
        repaint();
    }

    private void setDefaultImage() {
        profileImageLabel.setIcon(null);
        profileImageLabel.setText("No Image");
        profileImageLabel.setFont(new Font("Dialog", Font.PLAIN, 10));
    }
}