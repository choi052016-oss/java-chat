package dto.request;

import dto.type.DtoType;
import dto.response.DTO;

public class GetAllProfilesRequest extends DTO {
    
    public GetAllProfilesRequest() {
        super(DtoType.GET_ALL_PROFILES);
    }
}