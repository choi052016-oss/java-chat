package register; // 

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

// Thumbnailator 라이브러리 import
import net.coobird.thumbnailator.Thumbnails;

/**
 * 이미지 파일의 업로드, 리사이징 및 저장 관리를 위한 유틸리티 클래스입니다.
 */
public class ImageHandler {

    // ⚠️ 필수 수정! 이미지가 저장될 기본 경로를 실제 서버 환경에 맞게 변경해야 합니다.
    private static final String UPLOAD_DIR = System.getenv().getOrDefault("CHAT_UPLOAD_DIR", "uploads/"); 
    
    // 필수 요구사항: 지정된 리사이징 크기 (200x200 픽셀)
    private static final int TARGET_WIDTH = 200;
    private static final int TARGET_HEIGHT = 200;

    /**
     * 사용자가 선택한 원본 File을 받아서 리사이징 후 서버 폴더에 저장합니다.
     * @param originalFile 사용자가 선택한 원본 파일 (java.io.File)
     * @return 서버에 저장된 리사이징된 파일의 경로. 실패 시 null.
     */
    public String saveProfileImage(File originalFile) {
        if (originalFile == null || !originalFile.exists()) {
            return null;
        } 

        try {
            // 1. 저장할 파일명 생성 (UUID를 사용해 파일명 중복 방지)
            String originalFilename = originalFile.getName();
            // 확장자 추출
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String savedFilename = UUID.randomUUID().toString() + fileExtension;
            
            // 2. 최종 저장 경로 및 파일 객체 설정
            Path targetPath = Paths.get(UPLOAD_DIR, savedFilename);
            File targetFile = targetPath.toFile();
            
            // 저장 디렉토리가 없다면 생성
            if (!targetFile.getParentFile().exists()) {
                targetFile.getParentFile().mkdirs();
            }

            // 3. 이미지 리사이징 및 저장 (Thumbnailator 핵심 로직)
            Thumbnails.of(originalFile)
                      .size(TARGET_WIDTH, TARGET_HEIGHT) // 지정된 크기로 조정
                      .toFile(targetFile);

            // 4. DB 저장을 위해 저장된 파일의 경로를 반환
            return UPLOAD_DIR + savedFilename;

        } catch (IOException e) {
            System.err.println("이미지 파일 처리 중 I/O 오류 발생: " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.err.println("이미지 처리 중 기타 오류 발생: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
