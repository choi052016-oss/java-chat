package view.frame;

import app.Application;
import dto.request.LoginRequest; 
import network.WeatherAPI; 
import domain.WeatherInfo; 

import javax.swing.*;
import java.awt.*; 
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.SwingWorker; 

public class LoginFrame extends JFrame implements ActionListener {

    LobbyFrame lobbyFrame;

    JLabel weatherLabel = new JLabel("오늘의 날씨: 로딩 중...", SwingConstants.CENTER);
    JLabel idLabel = new JLabel("아이디 ");
    JLabel passwordLabel = new JLabel("비밀번호 ");
    JTextField idTextF = new JTextField(20);
    JPasswordField passwordTextF = new JPasswordField(20);
    
    // 버튼들
    JButton loginBtn = new JButton("로그인");
    JButton registerBtn = new JButton("회원가입");
    JButton changeIdBtn = new JButton("아이디 변경");      // [복구]
    JButton changePwBtn = new JButton("비밀번호 변경");  // [복구]
    JButton adminLoginBtn;                               // [복구]

    public LoginFrame(LobbyFrame lobbyFrame) {
        this.lobbyFrame = lobbyFrame;
        setLayout(null);

        // 1. [복구] 관리자 버튼 (톱니바퀴)
        adminLoginBtn = new JButton("⚙️"); 
        adminLoginBtn.setBounds(530, 10, 45, 45); 
        adminLoginBtn.setMargin(new Insets(0, 0, 0, 0)); 
        adminLoginBtn.setFont(new Font("SansSerif", Font.PLAIN, 20));
        adminLoginBtn.setToolTipText("관리자 모드로 로그인 시도");
        adminLoginBtn.setBorderPainted(false); 
        adminLoginBtn.setContentAreaFilled(false); 
        adminLoginBtn.setFocusPainted(false);
        adminLoginBtn.addActionListener(this);
        add(adminLoginBtn);

        // 2. 날씨 라벨
        weatherLabel.setBounds(50, 5, 450, 40); 
        weatherLabel.setForeground(new Color(50, 150, 255)); 
        Font systemFont = UIManager.getFont("Label.font");
        if (systemFont == null) systemFont = new Font("Malgun Gothic", Font.BOLD, 16);
        weatherLabel.setFont(systemFont.deriveFont(Font.BOLD, 20f));
        add(weatherLabel);

        // 3. 입력 필드
        idLabel.setBounds(100, 70, 100, 50); 
        add(idLabel);
        idTextF.setBounds(200, 70, 300, 50); 
        add(idTextF);
        
        passwordLabel.setBounds(100, 140, 100, 50); 
        add(passwordLabel);
        passwordTextF.setBounds(200, 140, 300, 50); 
        add(passwordTextF);
        
        // 4. 로그인 & 회원가입 버튼
        loginBtn.setBounds(150, 220, 145, 40); 
        loginBtn.addActionListener(this);
        add(loginBtn);
        
        registerBtn.setBounds(305, 220, 145, 40); 
        registerBtn.addActionListener(this);
        add(registerBtn);
        
        // 5. [복구] 변경 버튼들 (하단 배치)
        changeIdBtn.setBounds(150, 270, 145, 40);
        changeIdBtn.addActionListener(this);
        add(changeIdBtn);
        
        changePwBtn.setBounds(305, 270, 145, 40);
        changePwBtn.addActionListener(this);
        add(changePwBtn);

        setSize(600, 400);
        setLocationRelativeTo(null);
        fetchAndDisplayWeather(); 
        setVisible(true);
    }
    
    private void fetchAndDisplayWeather() {
        weatherLabel.setText("오늘의 날씨: 현재 위치 날씨를 가져오는 중...");
        new SwingWorker<WeatherInfo, Void>() {
            @Override
            protected WeatherInfo doInBackground() throws Exception {
                return network.WeatherAPI.getCurrentWeather(); 
            }
            @Override
            protected void done() {
                try {
                    WeatherInfo weatherInfo = get();
                    weatherLabel.setText("오늘의 날씨: " + weatherInfo.toDisplayString());
                } catch (Exception e) {
                    weatherLabel.setText("오늘의 날씨: 정보를 가져올 수 없습니다. 🌧️");
                }
            }
        }.execute(); 
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        // [로그인] (일반 또는 관리자)
        if (source == loginBtn || source == adminLoginBtn) {
            String id = idTextF.getText();
            String password = new String(passwordTextF.getPassword());

            if (id.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "아이디를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (password.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "비밀번호를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 플래그 설정
            if (source == adminLoginBtn) {
                Application.isAdminLogin = true;
                System.out.println("[LoginFrame] 관리자 모드(⚙️) 로그인 시도...");
            } else {
                Application.isAdminLogin = false;
                System.out.println("[LoginFrame] 일반 로그인 시도...");
            }

            // 전송
            Application.sender.sendMessage(new LoginRequest(id, password));
            
            // UI 잠금
            loginBtn.setEnabled(false);
            registerBtn.setEnabled(false);
            adminLoginBtn.setEnabled(false);
            changeIdBtn.setEnabled(false);
            changePwBtn.setEnabled(false);
            idTextF.setEditable(false);
            passwordTextF.setEditable(false);
            
        } 
        // [회원가입]
        else if (source == registerBtn) {
            new RegisterFrame();
            this.dispose(); 
        }
        // [아이디 변경]
        else if (source == changeIdBtn) {
            new ChangeIdFrame(); 
        }
        // [비밀번호 변경]
        else if (source == changePwBtn) {
            new ChangePasswordFrame(); // (파일명이 ChangePwFrame이면 그걸로 수정하세요)
        }
    }
    
    /**
     * UI 활성화 (로그인 실패 시 등 호출)
     */
    public void resetUI() {
        loginBtn.setEnabled(true);
        registerBtn.setEnabled(true);
        adminLoginBtn.setEnabled(true);
        changeIdBtn.setEnabled(true);
        changePwBtn.setEnabled(true);
        idTextF.setEditable(true);
        passwordTextF.setEditable(true);
    }
    
    public void notifyLoginFailed() {
        resetUI();
        JOptionPane.showMessageDialog(this, "아이디 또는 비밀번호가 올바르지 않습니다.", "로그인 실패", JOptionPane.ERROR_MESSAGE);
    }
}