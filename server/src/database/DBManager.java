package database; 

import java.sql.Connection;
import java.sql.DriverManager;

public class DBManager {

    private static final String URL = System.getenv().getOrDefault("CHAT_DB_URL", "jdbc:oracle:thin:@localhost:1522/xe"); 
    private static final String USERNAME = System.getenv("CHAT_DB_USER");
    private static final String PASSWORD = System.getenv("CHAT_DB_PASSWORD");

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            
            if (conn == null) {
                // [수정] System.err -> System.out
                System.out.println("!!! DB 연결 실패: conn 객체가 null입니다. URL, ID, PW를 확인하세요.");
            }
            
        } catch (Exception e) {
            // [수정] System.err -> System.out
            System.out.println("--- DB 연결 오류 ---");
            System.out.println("URL: " + URL);
            System.out.println("Username: " + USERNAME);
            System.out.println("오류 메시지: " + e.getMessage());
            e.printStackTrace(System.out); // [수정] 오류 스택도 System.out으로 출력
            System.out.println("--------------------");
        }
        return conn;
    }
}