package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class AddProfilePathColumn {

    // ⚠️ register.java의 DB 연결 정보를 그대로 사용합니다.
    private static final String DB_URL = System.getenv().getOrDefault("CHAT_DB_URL", "jdbc:oracle:thin:@localhost:1522/xe");
    private static final String DB_USER = System.getenv("CHAT_DB_USER");
    private static final String DB_PASS = System.getenv("CHAT_DB_PASSWORD");
    
    // 테이블 이름은 register.java의 INSERT 구문에 있는 'profile'을 사용하겠습니다.
    // PROFILE_PICTURE 컬럼과 구분하기 위해 PROFILE_IMAGE_PATH로 컬럼명을 지정합니다.
    private static final String TABLE_NAME = "profile"; 
    
    // 컬럼 추가 SQL (경로 저장을 위해 VARCHAR(255) 사용)
    private static final String ALTER_SQL = 
        "ALTER TABLE " + TABLE_NAME + " ADD PROFILE_IMAGE_PATH VARCHAR(255)";

    public static void main(String[] args) {
        
        Connection conn = null;
        Statement stmt = null;
        
        System.out.println("Oracle DB 컬럼 추가를 시작합니다...");

        try {
            // 1. JDBC 드라이버 로드
            Class.forName("oracle.jdbc.driver.OracleDriver");
            
            // 2. DB 연결
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            stmt = conn.createStatement();
            
            // 3. SQL 실행
            stmt.execute(ALTER_SQL);
            
            System.out.println("✅ " + TABLE_NAME + " 테이블에 PROFILE_IMAGE_PATH 컬럼이 성공적으로 추가되었습니다.");

        } catch (ClassNotFoundException e) {
            System.err.println("❌ Oracle JDBC 드라이버를 찾을 수 없습니다.");
            e.printStackTrace();
        } catch (SQLException e) {
            // ORA-01430: column being added already exists in table
            if (e.getErrorCode() == 1430) {
                 System.out.println("⚠️ 컬럼이 이미 존재합니다. (코드: " + e.getErrorCode() + ")");
            } else {
                 System.err.println("❌ DB 작업 중 오류 발생 (코드: " + e.getErrorCode() + ")");
                 e.printStackTrace();
            }
        } finally {
            // 4. 리소스 정리
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
