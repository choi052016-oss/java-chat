package dto.request;

import dto.type.DtoType;

public class IdCheckRequest extends DTO {
    private String id;

    public IdCheckRequest(String id) {
        super(DtoType.ID_CHECK); // 부모에게 타입 전달
        this.id = id;
    }

    public String getId() { return id; }

    @Override
    public String toString() {
        // 서버가 "타입:아이디" 형태로 받을 수 있게 포맷팅
        return getType() + ":" + id;
    }
}