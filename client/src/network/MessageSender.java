package network;

import dto.request.DTO; // DTO 부모 클래스 import
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class MessageSender {

    Socket socket;
    PrintWriter writer;

    public MessageSender(Socket socket) {
        this.socket = socket;
        try {
            // autoFlush=true 설정 (println 호출 시 즉시 전송)
            this.writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // [최적화된 sendMessage]
    // 모든 Request DTO는 DTO 클래스를 상속받고 toString()을 구현했으므로,
    // 굳이 switch 문으로 하나하나 캐스팅할 필요 없이 바로 보내면 됩니다.
    public void sendMessage(DTO dto) {
        if (writer == null) return;
        
        try {
            String message = dto.toString(); // DTO의 내용을 문자열로 변환 (타입:내용)
            writer.println(message); // 서버로 전송
            
            // 전송 로그 (디버깅용)
            // System.out.println("[ClientSender] 전송됨: " + message);
            
            if (writer.checkError()) {
                System.out.println("❌ [ClientSender] 전송 중 에러 발생 (연결 끊김?)");
            }
        } catch (Exception e) {
            System.out.println("❌ [ClientSender] 전송 실패:");
            e.printStackTrace();
        }
    }
}