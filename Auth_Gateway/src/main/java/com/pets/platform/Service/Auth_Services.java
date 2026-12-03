package com.pets.platform.Service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.pets.platform.dto.request.Refresh_request;
import com.pets.platform.exception.CustomException;
import com.pets.platform.exception.ErrorCode;
import com.pets.platform.jwt.TokenProvider;
import com.pets.platform.redis.Redis_Service;


@Service
public class Auth_Services {

	private Logger logger = LoggerFactory.getLogger(this.getClass());
	private TokenProvider token;
	private final Redis_Service redis_services;
	
	public Auth_Services(TokenProvider token ,Redis_Service redis_services) {
		this.token = token;
		this.redis_services =redis_services;
	}
	
	public Map<String, Object> validateSession(String sessionId) {
		Map<String, Object> result = new HashMap<>();
		Map<Object, Object> sessionInfo = redis_services.findSessionBySessionId(sessionId);
        if (sessionInfo == null || sessionInfo.isEmpty()) {
            throw new CustomException(ErrorCode.SESSION_NOT_FOUND);
        }
        
        // 3. 세션 내부 필수값 확인
        Object userIdObj = sessionInfo.get("userId");
        Object accessExpObj = sessionInfo.get("accessExp");
        Object refreshExpObj = sessionInfo.get("refreshExp");
        Object accessTokenObj = sessionInfo.get("accessToken");
        Object refreshTokenObj = sessionInfo.get("refreshToken");
        Object savedSessionIdObj = sessionInfo.get("sessionId");
        
        if (userIdObj == null || accessExpObj == null || refreshExpObj == null || savedSessionIdObj == null) {
            throw new CustomException(ErrorCode.INVALID_SESSION);
        }
        String userId = userIdObj.toString();
        String savedSessionId = savedSessionIdObj.toString();

        if (!sessionId.equals(savedSessionId)) {
            throw new CustomException(ErrorCode.INVALID_SESSION);
        }

        long now = System.currentTimeMillis();
        long accessExp;
        long refreshExp;

        try {
            accessExp = Long.parseLong(accessExpObj.toString());
            refreshExp = Long.parseLong(refreshExpObj.toString());
        } catch (NumberFormatException e) {
            throw new CustomException(ErrorCode.INVALID_SESSION);
        }

        String accessToken = accessTokenObj != null ? accessTokenObj.toString() : null;
        boolean reissued = false;

        // 4. access token 유효성 확인
        if (now > accessExp) {
              logger.info("재발급");
            // refresh token 자체가 없으면 재발급 불가
            if (refreshTokenObj == null || refreshTokenObj.toString().isBlank()) {
                throw new CustomException(ErrorCode.SESSION_REFRESH_TOKEN_MISSING);
            }

            // refresh token도 만료
            if (now > refreshExp) {
                redis_services.deleteSession(sessionId);
                throw new CustomException(ErrorCode.SESSION_EXPIRED);
            }

            // 5. access token 재발급
            Map<String, Object> newToken = token.reissue_access(userId);

            if (newToken == null || newToken.isEmpty() || newToken.get("access_token") == null) {
                throw new CustomException(ErrorCode.TOKEN_REISSUE_FAILED);
            }

            accessToken = newToken.get("access_token").toString();

            long newAccessExp;
            try {
                if (newToken.get("accessExp") != null) {
                    newAccessExp = Long.parseLong(newToken.get("accessExp").toString());
                } else if (newToken.get("exp") != null) {
                    newAccessExp = Long.parseLong(newToken.get("exp").toString());
                } else {
                    throw new CustomException(ErrorCode.TOKEN_REISSUE_FAILED);
                }
            } catch (NumberFormatException e) {
                throw new CustomException(ErrorCode.TOKEN_REISSUE_FAILED);
            }

            // 6. Redis 세션 갱신
            redis_services.updateAccessToken(sessionId, accessToken, newAccessExp, now);

            accessExp = newAccessExp;
            reissued = true;

        } else {
        	logger.info("토큰 유효");
            // access token 유효하면 마지막 접근 시간만 갱신
            redis_services.updateLastAccessAt(sessionId, now);
        }

        // 7. 반환
        result.put("userId", userId);
        result.put("accessToken", accessToken);
        result.put("accessExp", accessExp);
        result.put("refreshExp", refreshExp);
        result.put("reissued", reissued);
        result.put("sessionId", sessionId);
		
		
		return result;
	}
	
	public Map<String, Object>refresh_Token(String refresh_token/*, Refresh_request infos*/){
		Map<String, Object> result = new HashMap<>();
		logger.info("리프레쉬 :" +refresh_token );
		/*
		if(refresh_token != null) {
			logger.info("리프레쉬 토큰 유효함 엑세스 토큰 ");
			Map<String, Object> data = new HashMap<>();
			data = token.reissue_access(infos.getId());
			logger.info("생성된 access_token :" + data);
			result.put("code", 200);
			result.put("msg", "엑세스 토큰 재발급 성공");
			result.put("resultCode", "S0001");
			result.put("data", data);
			return result;
		}else {
			if(!"login".equals(infos.getContext())) {
				logger.info("세션 망료로 강제 로그인 ");
				throw new CustomException(ErrorCode.JWT_EXPIRED);
			}else {
				Map<String, Object>TokenInfo = new HashMap<>();
				TokenInfo = token.CreateToken(infos.getId());
                logger.info("토큰 생성 결과 :" + TokenInfo);
				result.put("code", 200);
				result.put("msg", "모든 토큰 재생성 완료");
				result.put("resultCode", "S0001");
				result.put("data", TokenInfo);
			}
		}	
		*/
		return result;
		
	}
}
