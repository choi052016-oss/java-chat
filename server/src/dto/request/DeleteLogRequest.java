package dto.request;

import dto.type.DtoType;
import dto.response.*;

public class DeleteLogRequest extends DTO {
    
    private int logId;

    public DeleteLogRequest(int logId) {
        super(DtoType.DELETE_LOG);
        this.logId = logId;
    }

    @Override
    public String toString() {
        // "DELETE_LOG:123"
        return super.toString() + this.logId;
    }
}