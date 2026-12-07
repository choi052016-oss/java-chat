package view.frame;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import javafx.concurrent.Worker.State;

import javax.swing.*;
import java.awt.*;

public class AddressSearchDialog extends JDialog {

    private JTextField zipcodeField;
    private JTextField addressField;
    private JTextField detailAddressField;

    // ----------------------------------------------------------------------
    // 1. JS Bridge 클래스
    // ----------------------------------------------------------------------
    public static class JSBridge {
        private JTextField zipField;
        private JTextField addrField;
        private JDialog dialog;
        private JTextField detailAddrField;

        public JSBridge(JTextField zipField, JTextField addrField, JTextField detailAddrField, JDialog dialog) {
            this.zipField = zipField;
            this.addrField = addrField;
            this.detailAddrField = detailAddrField;
            this.dialog = dialog;
        }

        // JavaScript에서 호출되는 콜백 메서드 (주소 검색 완료 시)
        public void setAddress(String zonecode, String roadAddress) {
            SwingUtilities.invokeLater(() -> {
                try {
                    this.zipField.setText(zonecode);
                    this.addrField.setText(roadAddress);
                    this.dialog.dispose(); 
                    if (this.detailAddrField != null) {
                        this.detailAddrField.requestFocusInWindow(); 
                    }
                } catch (Exception e) {
                    System.err.println("[JAVA EXCEPTION] 주소 필드 업데이트 중 오류: " + e.getMessage());
                }
            });
        }
    }

    // ----------------------------------------------------------------------
    // 2. 생성자
    // ----------------------------------------------------------------------
    public AddressSearchDialog(JFrame parent, 
                               JTextField zipcodeField, JTextField addressField, JTextField detailAddressField) {
        super(parent, "주소 검색", true);
        
        this.zipcodeField = zipcodeField;
        this.addressField = addressField;
        this.detailAddressField = detailAddressField;

        setSize(700, 600);
        setMinimumSize(new Dimension(500, 500));
        setLocationRelativeTo(parent);
        
        this.setLayout(new BorderLayout()); 

        final JFXPanel jfxPanel = new JFXPanel();
        this.getContentPane().add(jfxPanel, BorderLayout.CENTER);

        Platform.runLater(() -> {
            WebView webView = new WebView();
            WebEngine webEngine = webView.getEngine();
            
            webEngine.setJavaScriptEnabled(true);
            
            // NOTE: 경고창을 잡아 콘솔에 출력하는 핸들러만 유지
            webEngine.setOnAlert(event -> System.err.println("[JS ALERT] " + event.getData()));
            
            JSBridge jsBridge = new JSBridge(this.zipcodeField, this.addressField, this.detailAddressField, this);
            
            webEngine.getLoadWorker().stateProperty().addListener((observable, oldState, newState) -> {
                if (newState == State.SUCCEEDED) {
                    try {
                        // 1. 자바 객체를 window.app에 바인딩
                        JSObject window = (JSObject) webEngine.executeScript("window"); 
                        window.setMember("app", jsBridge); 
                        
                    } catch (Exception e) {
                        System.err.println("JS Bridge 연결 오류: " + e.getMessage());
                    }
                }
            });
            
            webEngine.loadContent(getHtmlContent());

            Scene scene = new Scene(webView);
            jfxPanel.setScene(scene);
        });
    }

    // ----------------------------------------------------------------------
    // 3. Daum Postcode Embed HTML 콘텐츠 (위젯 표시 보장)
    // ----------------------------------------------------------------------
    private String getHtmlContent() {
        // 주소 위젯 표시를 위해 DOMContentLoaded에서 즉시 실행하도록 수정합니다.
        // Text Blocks을 사용하여 문자열 연결 오류를 방지합니다. (Java 15 이상 지원)
        String htmlContent = """
            <html>
            <head>
            <meta charset='UTF-8'>
            <meta name='viewport' content='width=device-width, initial-scale=1.0'>
            <script charset='UTF-8' src='https://t1.daumcdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js'></script>
            <style>
            body, html { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; }
            #wrap { width: 100%; height: 100%; position: relative; }
            </style>
            </head>
            <body>
            <div id='wrap'></div>
            <script>
            document.addEventListener('DOMContentLoaded', function() {
                if (typeof daum === 'undefined' || typeof daum.Postcode === 'undefined') {
                    document.getElementById('wrap').innerHTML = '<div style="padding:20px;text-align:center;color:red;">API 로드 실패. 네트워크 확인 필요.</div>';
                    return;
                }
                
                new daum.Postcode({
                    oncomplete: function(data) {
                        var roadAddr = data.roadAddress;
                        var zonecode = data.zonecode;
                        
                        // 콜백 로직 (가장 단순화)
                        if (window.app && typeof window.app.setAddress === 'function') {
                            window.app.setAddress(zonecode, roadAddr);
                        } else {
                            alert('콜백 실패: window.app.setAddress 함수를 찾을 수 없음.');
                        }
                    },
                    width : '100%',
                    height : '100%'
                }).embed(document.getElementById('wrap'));
            }, false);
            </script>
            </body>
            </html>
            """;
        return htmlContent;
    }
}
