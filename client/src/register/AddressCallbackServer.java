package register; 

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 카카오 주소 API 콜백을 받기 위한 임시 로컬 HTTP 서버.
 * 브라우저에서 주소 선택 시 /callback 경로로 데이터를 받아 RegisterFrame으로 전달합니다.
 * 또한 루트("/") 요청 시 kakao_postcode_server.html 파일을 직접 서빙합니다.
 */
public class AddressCallbackServer {

    private static final Logger logger = Logger.getLogger(AddressCallbackServer.class.getName());
    private HttpServer server;
    private final BlockingQueue<String> resultQueue = new ArrayBlockingQueue<>(1);
    private final int port;
    
    // 타임아웃 시간 (초)
    private static final long WAIT_TIMEOUT_SECONDS = 120;

    public AddressCallbackServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // --- 🔽 2개의 경로 핸들러 설정 🔽 ---
        server.createContext("/", this::handleFileRequest); // HTML 파일 서빙 핸들러
        server.createContext("/callback", new CallbackHandler()); // 콜백 데이터 처리 핸들러
        
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.start();
        System.out.println("✅ Address Callback Server started on port " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0); // 즉시 종료
            logger.info("Address Callback Server stopped.");
        }
    }

    // HTML 파일 서빙 요청 (/) 처리
    private void handleFileRequest(HttpExchange exchange) throws IOException {
        // [주의] 이 파일은 프로젝트 최상위 폴더(src 폴더와 같은 위치)에 있어야 합니다.
        final String HTML_FILE_NAME = "kakao_postcode_server.html";
        OutputStream os = exchange.getResponseBody();
        byte[] responseBytes;

        try {
            File file = new File(HTML_FILE_NAME);
            if (!file.exists()) {
                throw new FileNotFoundException("파일을 찾을 수 없습니다: " + HTML_FILE_NAME);
            }

            responseBytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            
        } catch (FileNotFoundException e) {
            System.err.println("HTML File not found: " + e.getMessage());
            String errorMsg = "<html><body><h1>404 Not Found</h1><p>" + e.getMessage() + "</p></body></html>";
            responseBytes = errorMsg.getBytes("UTF-8");
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(404, responseBytes.length);

        } catch (Exception e) {
            System.err.println("File serving error: " + e.getMessage());
            String errorMsg = "<html><body><h1>500 Internal Server Error</h1><p>" + e.getMessage() + "</p></body></html>";
            responseBytes = errorMsg.getBytes("UTF-8");
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(500, responseBytes.length);
        }
        
        os.write(responseBytes);
        os.close();
        exchange.close();
    }
    
    public String waitForResult() throws InterruptedException {
        // 큐에서 데이터를 기다림
        return resultQueue.poll(WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    // /callback 요청 처리 핸들러 (내부 클래스)
    private class CallbackHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String addressData = null;
            String responseBody;
            
            // 1. 쿼리 파싱
            if (query != null && query.startsWith("data=")) {
                try {
                    addressData = URLDecoder.decode(query.split("data=")[1], "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    logger.log(Level.WARNING, "Failed to decode address data", e);
                }
            }

            // 2. 데이터 처리 및 응답 생성
            if (addressData != null) {
                logger.info("Received address data: " + addressData);
                resultQueue.offer(addressData); // 큐에 데이터 삽입
                
                // [핵심] 브라우저 종료 시도 및 안내 메시지 HTML
                responseBody = "<html><head>"
                        + "<meta charset='UTF-8'>"
                        + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                        + "<style>"
                        + "body { font-family: 'Malgun Gothic', sans-serif; text-align: center; padding-top: 50px; background-color: #f0f2f5; }"
                        + ".box { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); display: inline-block; }"
                        + "h2 { color: #4CAF50; margin-bottom: 10px; }"
                        + "p { color: #555; font-size: 14px; }"
                        + ".close-msg { color: #e53935; font-weight: bold; margin-top: 20px; }"
                        + "</style>"
                        + "</head><body>"
                        + "<div class='box'>"
                        + "  <h2>✅ 주소 선택 완료!</h2>"
                        + "  <p>회원가입 화면에 주소가 입력되었습니다.</p>"
                        + "  <p class='close-msg' id='msg'>창이 닫히고 있습니다...</p>"
                        + "</div>"
                        + "<script>"
                        + "  // 1차 시도: 일반적인 닫기"
                        + "  window.close();"
                        + "  "
                        + "  // 2차 시도: '나를 내가 열었다'고 속이고 닫기 (크롬 우회 시도)"
                        + "  window.open('','_self').close();"
                        + "  "
                        + "  // 3차 시도: 0.5초 뒤에도 안 닫히면 안내 문구 변경"
                        + "  setTimeout(function() {"
                        + "      document.getElementById('msg').innerHTML = '보안상 자동으로 닫히지 않습니다.<br><b>상단의 X 버튼을 눌러 닫아주세요.</b>';"
                        + "  }, 500);" 
                        + "</script>"
                        + "</body></html>";
            } else {
                logger.warning("No address data found in callback request.");
                responseBody = "<html><body><h1>오류</h1><p>주소 데이터를 받지 못했습니다.</p><script>window.close();</script></body></html>";
                resultQueue.offer(""); // 오류가 났더라도 큐를 풀어주기 위해 빈 문자열 삽입
            }

            // 3. 브라우저에게 응답 전송
            sendResponse(exchange, responseBody);
        }

        private void sendResponse(HttpExchange exchange, String responseBody) throws IOException {
            byte[] responseBytes = responseBody.getBytes("UTF-8");
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
        }
    }
}