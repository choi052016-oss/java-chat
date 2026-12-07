package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class SearchProfilesRequest extends DTO {
    
    private String keyword; // 검색어 (ID 또는 닉네임)

    public SearchProfilesRequest(String keyword) {
        super(DtoType.SEARCH_PROFILES);
        this.keyword = keyword;
    }

    @Override
    public String toString() {
        // 부모의 "SEARCH_PROFILES:" 뒤에 검색어를 붙여서 전송
        return super.toString() + keyword;
    }
}