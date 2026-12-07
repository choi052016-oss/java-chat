package dto.request;

import dto.type.DtoType;

public class SearchProfilesRequest extends DTO {
    
    private String searchTerm;
    
    public SearchProfilesRequest(String searchTerm) {
        super(DtoType.SEARCH_PROFILES);
        this.searchTerm = searchTerm;
    }
    
    @Override
    public String toString() {
        // "SEARCH_PROFILES:검색어"
        return super.toString() + this.searchTerm;
    }
}