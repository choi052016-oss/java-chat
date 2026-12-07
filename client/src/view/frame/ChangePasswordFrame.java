package view.frame;

import app.Application;
import dto.request.ChangePasswordRequest;
import javax.swing.*;
import java.awt.*;

public class ChangePasswordFrame extends JFrame {
    
    JTextField userPasswordF = new JTextField(15); 
    JPasswordField idF = new JPasswordField(15);
    JTextField newPasswordF = new JTextField(15);
    JButton submitBtn = new JButton("변경하기");

    public ChangePasswordFrame() {
        super("비밀번호 변경");
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("현재 비밀번호:", SwingConstants.CENTER)); add(userPasswordF);
        add(new JLabel("아이디:", SwingConstants.CENTER)); add(idF);
        add(new JLabel("새로운 비밀번호:", SwingConstants.CENTER)); add(newPasswordF);
        add(new JLabel("")); add(submitBtn);

        submitBtn.addActionListener(e -> {
            String userPassword = userPasswordF.getText();
            String id = new String(idF.getPassword());
            String newPassword = newPasswordF.getText();
            
            if(userPassword.isEmpty() || id.isEmpty() || newPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "모든 항목을 입력해주세요."); 
                return;
            }
            
            Application.sender.sendMessage(new ChangePasswordRequest(userPassword, id, newPassword));
            
            JOptionPane.showMessageDialog(this, "변경 요청을 보냈습니다.");
            dispose();
        });

        setSize(300, 200);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}