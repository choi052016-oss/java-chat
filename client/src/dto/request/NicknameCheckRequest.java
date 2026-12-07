package dto.request;

import dto.type.DtoType;

public class NicknameCheckRequest extends DTO {
    private String nickname;

    public NicknameCheckRequest(String nickname) {
        super(DtoType.NICKNAME_CHECK);
        this.nickname = nickname;
    }

    public String getNickname() { return nickname; }

    @Override
    public String toString() {
        return getType() + ":" + nickname;
    }
}