package view.frame;

import app.Application;
import dto.request.ChangeIdRequest;
import javax.swing.*;
import java.awt.*;

public class ChangeIdFrame extends JFrame {
    
    JTextField userIdF = new JTextField(15); 
    JPasswordField passwordF = new JPasswordField(15);
    JTextField newIdF = new JTextField(15);
    JButton submitBtn = new JButton("변경하기");

    public ChangeIdFrame() {
        super("아이디 변경");
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("현재 아이디:", SwingConstants.CENTER)); add(userIdF);
        add(new JLabel("비밀번호:", SwingConstants.CENTER)); add(passwordF);
        add(new JLabel("새로운 아이디:", SwingConstants.CENTER)); add(newIdF);
        add(new JLabel("")); add(submitBtn);

        submitBtn.addActionListener(e -> {
            String currentId = userIdF.getText();
            String pw = new String(passwordF.getPassword());
            String newId = newIdF.getText();
            
            if(currentId.isEmpty() || pw.isEmpty() || newId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "모든 항목을 입력해주세요."); 
                return;
            }
            
            // [수정] 입력받은 currentId 변수를 DTO 생성자에 전달
            Application.sender.sendMessage(new ChangeIdRequest(currentId, pw, newId));
            
            JOptionPane.showMessageDialog(this, "변경 요청을 보냈습니다.");
            dispose();
        });

        setSize(300, 200);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}