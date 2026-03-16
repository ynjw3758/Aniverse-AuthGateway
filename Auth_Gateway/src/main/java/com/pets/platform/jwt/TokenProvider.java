package com.pets.platform.jwt;

import java.time.Duration;

import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.pets.platform.exception.CustomException;
import com.pets.platform.exception.ErrorCode;
import com.pets.platform.redis.Redis_Service;

import io.jsonwebtoken.Header;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.io.DecodingException;

@Service
public class TokenProvider {
	
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	   @Value("${jwt.security.key}")
	    private String secretKey;
	    int life_time  = 1000*60*24;
	    
	    @Autowired
	     private Redis_Service Redis;
	    
	    //access_token만 생성
	    public Map<String, Object>reissue_access(String id) {
			   Date create_time =new Date();
			   Date expiration =  new Date(create_time.getTime() + Duration.ofDays(1).toMillis());
			   long finish_time = 1000*60*10*6;
			   Map<String , Object> payload_info = new HashMap<String, Object>();
			   Map<String , Object> result = new HashMap<String, Object>();
	           String access_Token = "";
	           access_Token = Jwts.builder()
		                .setHeaderParam(Header.TYPE, Header.JWT_TYPE) // (1)
		                .claim("userid", id)
		                .setIssuer(id) // 토큰발급자(iss)
		                .setIssuedAt(create_time) // 발급시간(iat)
		                .setExpiration(new Date(create_time.getTime()+finish_time))
		                .setSubject(id) //  토큰 제목(subject)
		                .signWith(SignatureAlgorithm.HS256, Base64.getEncoder().encodeToString(secretKey.getBytes())) // 알고리즘, 시크릿 키
		                .compact();
	           payload_info = Jwts.parser().setSigningKey(secretKey.getBytes()).parseClaimsJws(access_Token).getBody();
	           result.put("access_token", access_Token);
	           result.put("exp", payload_info.get("exp").toString());
	    	
	    	return result;
	    }
	   
	    //최초 access_token, refresh_token  생성
	   public Map<String, Object> CreateToken(String id) {
		   logger.info("로그인 요청 후 토큰 생성");
		   Date create_time =new Date();
		   Date expiration =  new Date(create_time.getTime() + Duration.ofDays(1).toMillis());
		   long time = 1000*60*24;
		   long finish_time = 1000*60*60;
		   long refresh_time=1000L*60*60*24*30; //리프레쉬 토큰 30일
		   Map<String, Object> tokeninfo = new HashMap<String, Object>();
		   logger.info("타임 :" + refresh_time);
        String access_Token = "";
        access_Token = Jwts.builder()
	                .setHeaderParam(Header.TYPE, Header.JWT_TYPE) // (1)
	                .claim("userid", id)
	                .setIssuer(id) // 토큰발급자(iss)
	                .setIssuedAt(create_time) // 발급시간(iat)
	                .setExpiration(new Date(create_time.getTime()+finish_time))
	                .setSubject("access-token") //  토큰 제목(subject)
	                .signWith(SignatureAlgorithm.HS256, Base64.getEncoder().encodeToString(secretKey.getBytes())) // 알고리즘, 시크릿 키
	                .compact();
        
        String refresh_Token="";
        refresh_Token=Jwts.builder()
     		   .claim("userid", id)
	                .setExpiration(new Date(create_time.getTime()+refresh_time))
	                .setSubject("refresh-token")
	                .signWith(SignatureAlgorithm.HS256, Base64.getEncoder().encodeToString(secretKey.getBytes())) // 알고리즘, 시크릿 키
	                .compact();
        tokeninfo.put("access_token", access_Token);
        tokeninfo.put("refresh_token", refresh_Token);
        Map<String , Object> payload_info = new HashMap<String, Object>();
        
        payload_info = Jwts.parser().setSigningKey(secretKey.getBytes()).parseClaimsJws(access_Token).getBody();
        logger.info("페이로드 복호화 결과 : " + payload_info.get("exp").toString());

        Redis.setrefresh(id, refresh_Token, refresh_time);

        tokeninfo.put("exp", payload_info.get("exp").toString());
        logger.info("토큰 : " + tokeninfo);
	        return tokeninfo;
		   
	   }
	   
     //회원 정보 가져오기
	   public Map<String ,Object> parseJwtToken(String token) {
		   logger.info("jwt 복호화하여 데이터 추출");
		   logger.info("jwt : " + token);
		   return Jwts.parser().setSigningKey(secretKey.getBytes()).parseClaimsJws(token).getBody(); 
	   }
	   
	   //토큰 정보 조회
	   
	   public Claims parseAccessTokenOrThrow(String token) {
		    try {
		        return Jwts.parser()
		                .setSigningKey(secretKey.getBytes())
		                .parseClaimsJws(token)
		                .getBody();

		    } catch (ExpiredJwtException e) {
		        logger.error("엑세스 토큰 시간이 만료되었습니다");
		        throw new CustomException(ErrorCode.JWT_EXPIRED);

		    } catch (MalformedJwtException | DecodingException | IllegalArgumentException e) {
		        logger.error("JWT 형식이 올바르지 않습니다. token={}", token);
		        throw new CustomException(ErrorCode.JWT_INVALID);

		    } catch (SignatureException e) {
		        logger.error("JWT 서명이 올바르지 않습니다");
		        throw new CustomException(ErrorCode.JWT_UNAUTHORIZED);
		    }
		}
	   
	   //access_token 만료 시간 체크
	   /*
	   public boolean exp_validateToken(String token) {
		   logger.info("토큰 만료 시간 체크");
	        try {
	        	logger.info("아니 된거야?");
	            Jwts.parser().setSigningKey(secretKey.getBytes()).parseClaimsJws(token);
	            return true;
	        
	        } catch(ExpiredJwtException e) {
	            logger.error("엑세스 토큰 시간이 만료되었습니다");
	            throw new CustomException(ErrorCode.JWT_EXPIRED);
	            //return false;
	        } catch (MalformedJwtException | DecodingException | IllegalArgumentException e) {
	            // 토큰 형식 이상 / 깨짐
	        	logger.error("1 : "+token);
	            throw new CustomException(ErrorCode.JWT_INVALID);

	        } catch (SignatureException e) {
	            // 서명 위변조
	        	logger.error("2");
	            throw new CustomException(ErrorCode.JWT_UNAUTHORIZED);
	        }
	        
	    }
	    */
	   public boolean refresh_validate(String token, String id) {
		   logger.info("refresh_token 체크 : " + token);
		   logger.info("id : " + id);
	        try {
	            Jwts.parser().setSigningKey(secretKey.getBytes()).parseClaimsJws(token);
	            return true;
	        
	        } catch(ExpiredJwtException e) {
	            logger.error("refresh_token 시간이 만료되었습니다");
	            Redis.Delete_Refresh_token(id);
	            return false;
	        }
	    }  
	   
	   //엑세스 토큰 조회 통합 메소드 
	   public Map<String ,Object> access_check(HttpServletRequest request) {
			boolean success= false;
			boolean exp_check= false;
			Map<String, Object> result = new HashMap<String, Object>();
			
			String access_token="" , Real_accesstoken="";
			access_token =request.getHeader("Authorization").toString(); 
			logger.info("엑세스 토큰 :" + access_token);
			
			if (access_token == null || !access_token.startsWith("Bearer ")) {
			    throw new CustomException(ErrorCode.JWT_INVALID);
			}
			
			Real_accesstoken = access_token.split("Bearer")[1].trim();
			logger.info("access_token :" + Real_accesstoken);
			Claims claims = parseAccessTokenOrThrow(Real_accesstoken);
			String Connectid = claims.get("userid", String.class); 
			logger.info("Connectid :" + Connectid);
			result.put("code", 200);
			result.put("msg", "token is valide");
			result.put("id", Connectid);
			return result;
		}

	   //access_token 조회
	   public Map<String , Object>  ValidToken(String Token , String id){
		   Map<String , Object> result_data = new HashMap<String, Object>();
		   Map<String , Object> payload_info = new HashMap<String, Object>();
		   logger.info("사용자id :" + id + " , " + "token :" + Token);
		   payload_info = Jwts.parser().setSigningKey(secretKey.getBytes()).parseClaimsJws(Token).getBody();
		   if(payload_info.get("userid").toString().equals(id)) {
			   logger.info("payload 인증 완료");
			   result_data.put("resultcode", 200);
			   result_data.put("id", id);
		   }
		   
		   else {
			   result_data.put("resultcode",403);
			   result_data.put("id", id);
		   }
		   return result_data;
		   
	   }

}
