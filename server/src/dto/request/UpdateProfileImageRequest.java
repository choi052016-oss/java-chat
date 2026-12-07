package dto.request;

import dto.type.DtoType;
import java.util.Base64;
import dto.response.DTO;

public class UpdateProfileImageRequest extends DTO {
    
    private String userId;
    private String encodedImage; // Base64 이미지

    // [클라이언트용]
    public UpdateProfileImageRequest(String userId, byte[] imageBytes) {
        super(DtoType.UPDATE_PROFILE_IMAGE);
        this.userId = userId;
        if (imageBytes != null) {
            this.encodedImage = Base64.getEncoder().encodeToString(imageBytes);
        } else {
            this.encodedImage = "null";
        }
    }
    
    // [서버용]
    public UpdateProfileImageRequest(String message) {
        super(DtoType.UPDATE_PROFILE_IMAGE);
        // message: "id,encodedImage"
        String[] parts = message.split(",", 2);
        if (parts.length == 2) {
            this.userId = parts[0];
            this.encodedImage = parts[1];
        }
    }

    public String getUserId() { return userId; }
    
    public byte[] getImageBytes() {
        if (encodedImage == null || encodedImage.equals("null")) return null;
        try {
            return Base64.getDecoder().decode(encodedImage);
        } catch (Exception e) { return null; }
    }

    @Override
    public String toString() {
        return super.toString() + userId + "," + encodedImage;
    }
}