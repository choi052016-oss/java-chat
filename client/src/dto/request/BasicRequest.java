package dto.request;

import dto.type.DtoType;

public class BasicRequest extends DTO {
    
    // 데이터 없이 타입만 보내는 요청용 생성자
    public BasicRequest(DtoType type) {
        super(type);
    }

    @Override
    public String toString() {
        return getType() + ":";
    }
}