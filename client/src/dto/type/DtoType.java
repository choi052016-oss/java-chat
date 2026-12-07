package dto.type;

public enum DtoType {
    LOGIN,
    LOGIN_FAIL,
    
    // 채팅방 및 로비
    CHAT_ROOM_LIST,
    CREATE_CHAT,
    ENTER_CHAT,
    EXIT_CHAT,
    GET_CHAT_ROOM_USERS,
    
    // 메시지/로그
    MESSAGE,
    IMAGE_CHAT,
    PAST_LOGS,
    ALL_LOGS_RESPONSE,
    DELETE_LOG,
    
    // 초기화 및 유저 정보
    INIT,
    USER_LIST,
    GET_ALL_PROFILES,
    ALL_PROFILES_RESPONSE,
    SEARCH_PROFILES,
    SEARCH_PROFILES_RESPONSE,
    UPDATE_PROFILE_IMAGE,
    GET_PROFILE_DETAILS,
    
    // [핵심 추가] 중복 확인 및 보안
    ID_CHECK,          
    ID_CHECK_SUCCESS,  
    ID_CHECK_FAIL,     
    REQ_PRIVATE_CHAT,
    NICKNAME_CHECK,         // ★★★ 이 부분이 누락되었던 곳입니다! ★★★
    NICKNAME_CHECK_SUCCESS,
    NICKNAME_CHECK_FAIL,
    
    // 평가표 기능
    FIND_ID,           
    FIND_PW,           
    FIND_RESULT,       
    
    SEARCH_CHAT,       
    SEARCH_RESULT,     // 검색 결과
    INVITE_USER,
    GET_ALL_LOGS,
    DELETE_CHAT_ROOM,  // 관리자 방 삭제
    KICK_USER,
    
    // 가입
    SIGN_UP,
    SIGN_UP_SUCCESS,
    SIGN_UP_FAIL,

    CHANGE_PASSWORD,
    CHANGE_ID
}