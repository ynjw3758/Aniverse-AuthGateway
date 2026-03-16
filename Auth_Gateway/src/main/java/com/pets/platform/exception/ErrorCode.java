package com.pets.platform.exception;

public enum ErrorCode {
	
	// ---------- COMMON ----------
    INVALID_PARAMETER(400, "E0002", "요청 파라미터가 잘못되었습니다."),
    UNAUTHORIZED(401, "E0013", "인증 정보가 유효하지 않습니다."),
    URL_NOT_FOUND(404, "E0012", "요청 URL이 올바르지 않습니다."),
    BAD_GATEWAY(502, "E9998", "외부 서비스 호출 중 오류가 발생했습니다."),
    INTERNAL_SERVER_ERROR(500, "E9999", "서버 내부 오류가 발생했습니다."),

    // ---------- JWT ----------
    JWT_EXPIRED(401, "E0001", "토큰이 만료되었습니다."),
    JWT_INVALID(401, "E0002", "토큰 형식이 올바르지 않습니다."),
    JWT_UNAUTHORIZED(401, "E0003", "토큰 서명이 유효하지 않습니다."),
	
    // ---------- SESSION / BFF ----------
    INVALID_SESSION(401, "E0201", "세션 정보가 유효하지 않습니다."),
    SESSION_NOT_FOUND(401, "E0202", "세션 정보를 찾을 수 없습니다."),
    SESSION_EXPIRED(401, "E0203", "세션이 만료되었습니다. 다시 로그인해주세요."),
    SESSION_USER_MISMATCH(403, "E0204", "세션 사용자 정보가 일치하지 않습니다."),
    TOKEN_REISSUE_FAILED(401, "E0205", "토큰 재발급에 실패했습니다."),
    SESSION_REFRESH_TOKEN_MISSING(401, "E0206", "세션에 Refresh Token 정보가 없습니다.");
	
	private final int code;
    private final String erroCode;
    private final String message;

    ErrorCode(int code, String erroCode, String message) {
    	this.code = code;
        this.erroCode = erroCode;
        this.message = message;
    }
    
    public int getCode() { return code; }
    public String getErrorCode() {return erroCode;}
    public String getMessage() { return message; }
}
