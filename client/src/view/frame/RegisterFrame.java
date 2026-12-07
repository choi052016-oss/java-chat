package view.frame;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.net.URISyntaxException;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.concurrent.TimeUnit;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.io.UnsupportedEncodingException;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.FileNotFoundException;
import dto.request.SignUpRequest;
import dto.request.IdCheckRequest;
import dto.request.NicknameCheckRequest;
import java.util.Base64;
import dto.type.DtoType;
import app.Application;

public class RegisterFrame extends JFrame implements ActionListener {
    
    private static final int SERVER_PORT = 9090;
    private static final Logger logger = Logger.getLogger(RegisterFrame.class.getName());

    // Components
    private JLabel idLabel, pwLabel, pwConfirmLabel, nicknameLabel, nameLabel, sexLabel, birthLabel, phoneLabel, zipcodeLabel, addressLabel, detailAddressLabel, profilePicLabel;
    private JTextField zipcodeTextF, addressTextF, detailAddressTextF, idTextF, nicknameTextF, nameTextF, birthTextF, phoneTextF;
    private JPasswordField pwTextF, pwConfirmTextF;
    private JComboBox<String> sexComboBox;
    private JButton registerBtn, checkIdBtn, checkNicknameBtn, selectPicBtn, searchAddressBtn;
    
    // 비밀번호 강도 게이지
    private JProgressBar pwStrengthBar;
    private JLabel pwStrengthLabel;

    // State
    private byte[] selectedProfileImage = null; 
    public boolean isIdChecked = false;
    public boolean isNicknameChecked = false;

    public RegisterFrame() {
        super("회원가입");
        Application.registerFrame = this; 
        
        Font labelFont = new Font("Malgun Gothic", Font.BOLD, 14);
        Font fieldFont = new Font("Malgun Gothic", Font.PLAIN, 14);

        // --- 컴포넌트 초기화 ---
        idTextF = new JTextField();
        pwTextF = new JPasswordField();
        pwConfirmTextF = new JPasswordField();
        
        // 비밀번호 게이지 초기화
        pwStrengthBar = new JProgressBar(0, 100);
        pwStrengthBar.setValue(0);
        pwStrengthBar.setStringPainted(false);
        pwStrengthBar.setForeground(Color.RED);
        pwStrengthLabel = new JLabel("비밀번호를 입력하세요");
        pwStrengthLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 11));
        pwStrengthLabel.setForeground(Color.GRAY);

        nicknameTextF = new JTextField();
        nameTextF = new JTextField();
        birthTextF = new JTextField("YYYY-MM-DD");
        phoneTextF = new JTextField("010-XXXX-XXXX");
        phoneTextF.setForeground(Color.GRAY);
        phoneTextF.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (phoneTextF.getText().equals("010-XXXX-XXXX")) { phoneTextF.setText(""); phoneTextF.setForeground(Color.BLACK); }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (phoneTextF.getText().isEmpty()) { phoneTextF.setText("010-XXXX-XXXX"); phoneTextF.setForeground(Color.GRAY); }
            }
        });
        zipcodeTextF = new JTextField();
        addressTextF = new JTextField();
        detailAddressTextF = new JTextField();
        sexComboBox = new JComboBox<>(new String[]{"선택", "남성", "여성", "기타"});
        
        registerBtn = new JButton("회원가입 완료");
        checkIdBtn = new JButton("중복확인");
        checkNicknameBtn = new JButton("중복확인");
        selectPicBtn = new JButton("사진 선택");
        searchAddressBtn = new JButton("주소 검색");
        
        profilePicLabel = new JLabel("프로필 사진", SwingConstants.CENTER);
        profilePicLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        // --- 레이아웃 설정 ---
        setLayout(null);
        int y = 20, h = 30, gap = 45, lx = 50, fx = 200, fw = 200, btnW = 100;

        addComp(lx, y, "아이디", idTextF, checkIdBtn); y += gap;
        addComp(lx, y, "비밀번호", pwTextF, null); 
        
        // 게이지 배치
        pwStrengthBar.setBounds(fx, y + 32, 100, 5); 
        pwStrengthLabel.setBounds(fx + 110, y + 25, 200, 20);
        add(pwStrengthBar); add(pwStrengthLabel);
        y += gap;

        addComp(lx, y, "비밀번호 확인", pwConfirmTextF, null); y += gap;
        addComp(lx, y, "닉네임", nicknameTextF, checkNicknameBtn); y += gap;
        addComp(lx, y, "이름", nameTextF, null); y += gap;
        
        JLabel sexL = new JLabel("성별"); sexL.setBounds(lx, y, 150, h); sexL.setFont(labelFont); add(sexL);
        sexComboBox.setBounds(fx, y, fw, h); sexComboBox.setFont(fieldFont); add(sexComboBox); y += gap;
        
        addComp(lx, y, "생년월일", birthTextF, null); y += gap;
        addComp(lx, y, "전화번호", phoneTextF, null); y += gap;
        addComp(lx, y, "우편번호", zipcodeTextF, searchAddressBtn); y += gap;
        
        JLabel addrL = new JLabel("주소"); addrL.setBounds(lx, y, 150, h); addrL.setFont(labelFont); add(addrL);
        addressTextF.setBounds(fx, y, fw + btnW + 10, h); addressTextF.setEditable(false); addressTextF.setFont(fieldFont); add(addressTextF); y += gap;
        
        JLabel dAddrL = new JLabel("상세 주소"); dAddrL.setBounds(lx, y, 150, h); dAddrL.setFont(labelFont); add(dAddrL);
        detailAddressTextF.setBounds(fx, y, fw + btnW + 10, h); detailAddressTextF.setFont(fieldFont); add(detailAddressTextF);
        
        // 프로필 사진
        profilePicLabel.setBounds(600, 20, 150, 150); add(profilePicLabel);
        selectPicBtn.setBounds(600, 180, 150, h); add(selectPicBtn);
        
        // [수정] 회원가입 버튼 크기 고정 및 배치 (300x50)
        registerBtn.setBounds(fx, y + 50, 300, 50); registerBtn.setFont(labelFont); add(registerBtn);

        // --- 컴포넌트 추가 및 스타일 적용 (생략) ---
        // (스타일 적용 로직 유지)
        
        // --- 리스너 ---
        pwTextF.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { checkPasswordStrength(); }
            public void removeUpdate(DocumentEvent e) { checkPasswordStrength(); }
            public void insertUpdate(DocumentEvent e) { checkPasswordStrength(); }
        });

        searchAddressBtn.addActionListener(e -> openAddressSearch());
        selectPicBtn.addActionListener(e -> selectProfilePicture());
        checkIdBtn.addActionListener(e -> checkIdDuplication());
        checkNicknameBtn.addActionListener(e -> checkNicknameDuplication());
        registerBtn.addActionListener(this); 

        // --- 프레임 설정 ---
        // [수정] 앱이 꺼지는 문제 해결: 창만 닫고 프로그램은 유지
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setLayout(null);
        setSize(800, 750);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void addComp(int x, int y, String label, Component field, JButton btn) {
        JLabel l = new JLabel(label);
        l.setBounds(x, y, 150, 30); l.setFont(new Font("Malgun Gothic", Font.BOLD, 14)); add(l);
        if (field != null) { field.setBounds(200, y, 200, 30); field.setFont(new Font("Malgun Gothic", Font.PLAIN, 14)); add(field); }
        if (btn != null) { btn.setBounds(410, y, 100, 30); btn.setFont(new Font("Malgun Gothic", Font.BOLD, 14)); add(btn); }
    }
    
    // 비밀번호 강도 체크 메서드
    private void checkPasswordStrength() {
        String pw = new String(pwTextF.getPassword());
        int score = 0;
        
        if (pw.isEmpty()) {
            pwStrengthBar.setValue(0);
            pwStrengthLabel.setText("비밀번호를 입력하세요");
            pwStrengthLabel.setForeground(Color.GRAY);
            return;
        }
        
        if (pw.length() >= 8) score += 20;
        if (pw.matches(".*[a-z].*")) score += 20;
        if (pw.matches(".*[A-Z].*")) score += 20;
        if (pw.matches(".*\\d.*")) score += 20;
        if (pw.matches(".*[!@#$%^&*].*")) score += 20;
        
        pwStrengthBar.setValue(score);
        
        if (score < 40) {
            pwStrengthBar.setForeground(Color.RED);
            pwStrengthLabel.setText("위험 (너무 단순함)");
        } else if (score < 60) {
            pwStrengthBar.setForeground(Color.ORANGE);
            pwStrengthLabel.setText("약함");
        } else if (score < 80) {
            pwStrengthBar.setForeground(Color.YELLOW);
            pwStrengthLabel.setText("보통");
        } else if (score < 100) {
            pwStrengthBar.setForeground(new Color(173, 255, 47)); 
            pwStrengthLabel.setText("안전");
        } else {
            pwStrengthBar.setForeground(new Color(0, 180, 0)); 
            pwStrengthLabel.setText("매우 안전 (완벽합니다!)");
        }
        
        pwStrengthLabel.setForeground(pwStrengthBar.getForeground());
    }

    // [피드백1 반영] ID 중복 확인 요청
    private void checkIdDuplication() {
        String id = idTextF.getText().trim();
        if (id.isEmpty()) { 
            JOptionPane.showMessageDialog(this, "아이디를 입력해주세요."); 
            return; 
        }
        Application.sender.sendMessage(new IdCheckRequest(id));
        isIdChecked = false; // 응답 받기 전 플래그 초기화
    }

    // [피드백3 반영] 닉네임 중복 확인 요청
    private void checkNicknameDuplication() {
        String nickname = nicknameTextF.getText().trim();
        if (nickname.isEmpty()) { JOptionPane.showMessageDialog(this, "닉네임을 입력해주세요."); return; }
        
        Application.sender.sendMessage(new NicknameCheckRequest(nickname));
        isNicknameChecked = false; // 응답 받기 전 플래그 초기화
    }
    
    @Override
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        if (evt.getSource() == registerBtn) {
            String id = idTextF.getText().trim();
            String password = new String(pwTextF.getPassword());
            String passwordConfirm = new String(pwConfirmTextF.getPassword());
            String nickname = nicknameTextF.getText().trim();
            
            // --- 유효성 검사 ---
            if (id.isEmpty() || password.isEmpty() || nickname.isEmpty()) {
                JOptionPane.showMessageDialog(this, "필수 항목을 모두 입력해주세요.");
                return;
            }
            if (!password.equals(passwordConfirm)) {
                JOptionPane.showMessageDialog(this, "비밀번호가 일치하지 않습니다.");
                return;
            }
            if (pwStrengthBar.getValue() < 60) {
                JOptionPane.showMessageDialog(this, "비밀번호가 너무 약합니다.", "보안 경고", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // --- 중복확인 플래그 최종 검사 ---
            if (!isIdChecked) { JOptionPane.showMessageDialog(this, "아이디 중복확인을 해주세요.", "필수 확인", JOptionPane.WARNING_MESSAGE); return; }
            if (!isNicknameChecked) { JOptionPane.showMessageDialog(this, "닉네임 중복확인을 해주세요.", "필수 확인", JOptionPane.WARNING_MESSAGE); return; }

            // --- 서버 전송 ---
            String fullAddress = addressTextF.getText() + " " + detailAddressTextF.getText();
            String safeAddress = fullAddress.replace("|", " ");
            
            SignUpRequest dto = new SignUpRequest(
                    id, password, nickname, nameTextF.getText(), (String)sexComboBox.getSelectedItem(),
                    birthTextF.getText(), phoneTextF.getText(), 
                    safeAddress, "C:\\", "user", this.selectedProfileImage
            );
            
            Application.sender.sendMessage(dto);
        }
    }

    // --- (이하 나머지 메서드와 내부 클래스 유지) ---
    private void openAddressSearch() {
        AddressCallbackServer server = new AddressCallbackServer(SERVER_PORT);
        try {
            new Thread(() -> { try { server.start(); } catch (IOException e) { logger.log(Level.SEVERE, "로컬 서버 시작 실패", e); } }).start();
            URI uri = new URI("http://localhost:" + SERVER_PORT + "/");
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(uri);
            new Thread(() -> {
                try {
                    String res = server.waitForResult();
                    if (res != null) {
                        String[] parts = res.split("\\|");
                        SwingUtilities.invokeLater(() -> { zipcodeTextF.setText(parts[0]); addressTextF.setText(parts[1]); });
                    }
                } catch(Exception e) { logger.log(Level.SEVERE, "주소 검색 대기 중 오류 발생", e); }
            }).start();
        } catch(Exception e) { logger.log(Level.SEVERE, "주소 검색 중 오류 발생", e); }
    }

    private void selectProfilePicture() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Image", "jpg", "png"));
        if(chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                this.selectedProfileImage = Files.readAllBytes(chooser.getSelectedFile().toPath());
                ImageIcon icon = new ImageIcon(this.selectedProfileImage);
                Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                profilePicLabel.setIcon(new ImageIcon(img));
                profilePicLabel.setText(null);
            } catch(Exception e) {}
        }
    }
    
    // AddressCallbackServer 내부 클래스 (stop() 오류 방지)
    private static class AddressCallbackServer {
        private HttpServer server;
        private BlockingQueue<String> resultQueue = new ArrayBlockingQueue<>(1);
        private int port;
        public AddressCallbackServer(int port) { this.port = port; this.resultQueue = new ArrayBlockingQueue<>(1); }
        public void start() throws IOException {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/", e -> {
                File f = new File("kakao_postcode_server.html");
                e.sendResponseHeaders(200, f.length());
                OutputStream os = e.getResponseBody();
                Files.copy(f.toPath(), os);
                os.close();
            });
            server.createContext("/callback", e -> {
                String q = e.getRequestURI().getQuery();
                if(q != null && q.contains("data=")) {
                    resultQueue.offer(URLDecoder.decode(q.split("data=")[1], "UTF-8"));
                }
                String res = "<html><body><h1>완료</h1><script>window.open('','_self').close(); window.close();</script></body></html>";
                e.sendResponseHeaders(200, res.length());
                e.getResponseBody().write(res.getBytes());
                e.close();
            });
            server.setExecutor(Executors.newSingleThreadExecutor());
            server.start();
        }
        public void stopServerInstance() { if(server!=null) server.stop(1); }
        public String waitForResult() throws InterruptedException {
            String res = resultQueue.poll(120, TimeUnit.SECONDS);
            stopServerInstance();
            return res;
        }
    }
}