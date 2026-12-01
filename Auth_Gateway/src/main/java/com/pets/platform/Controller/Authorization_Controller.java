package com.pets.platform.Controller;

import java.io.IOException;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.pets.platform.Service.Auth_Services;
import com.pets.platform.Service.Gateway_Services;
import com.pets.platform.dto.ProxyRequest;
import com.pets.platform.dto.request.Idrequest;
import com.pets.platform.dto.request.Refresh_request;
import com.pets.platform.jwt.TokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.ResponseCookie;

@RestController
@RequestMapping("/Pets-social")

public class Authorization_Controller {
	
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	private TokenProvider token;
	
	@Autowired
	private Gateway_Services gateway;
	
	private Auth_Services auth_Service;
	
	public Authorization_Controller(Auth_Services auth_Service) {
		this.auth_Service = auth_Service;
	}
	
	@PostMapping("/token/refresh")
	public ResponseEntity<Map<String, Object>>refresh_vali(
			@CookieValue(value = "SID", required = false) String sessionId,
			HttpServletResponse response){
		logger.info("sid:" + sessionId);
		Map<String, Object> result =new HashMap<>();
		result = auth_Service.refresh_Token(sessionId);
		return ResponseEntity.status(HttpStatus.OK).body(result);
		
	}
	
	@PostMapping("/gateway/api-upload/commit")
	public ResponseEntity<Map<String, Object>> UploadCommit(@RequestBody ProxyRequest proxyRequest){
		Map<String, Object> result = new HashMap<>();
		logger.info("파일 다 보내고 마지막 정보 보내기");
		return gateway.UploadCommit(proxyRequest);
	}
	
	@PostMapping("/gateway/api-upload")
	public ResponseEntity<Map<String, Object>>uploadProxy(HttpServletRequest request,
			                              InputStream body,
			                              @RequestHeader("Authorization") String accessToken,
			                              @RequestHeader("X-Filename") String filename,
			                              @RequestHeader(value = "X-Proxy-Service", required = false) String service,
			                              @RequestHeader(value = "X-Proxy-Endpoint", required = false) String endpoint,
			                              @RequestHeader(value = "X-Proxy-Method", required = false) String method,
			                              @RequestHeader(value = "X-File-Count", required = false) String fileCnt,
			                              @RequestHeader(value = "X-UserId", required = false) String UserId,
			                              @RequestHeader(value = "X-Batch_Id", required = false) String BatchId,
			                              @RequestHeader(value = "X-File-Index", required = false) int FileIndex
			) throws IOException{
		
		logger.info("파일 데이터 보자 :" + fileCnt);
		Map<String, Object> valid_token =new HashMap<String, Object>();
		ProxyRequest request_infos = new ProxyRequest();
		request_infos.setService(service);
		request_infos.setMethod(method);
		request_infos.setEndpoint(endpoint);
		if(FileIndex ==0) {
			valid_token =token.access_check(request);
		       logger.info("토큰 결과 :" + valid_token);
		    if(valid_token.get("code").equals(401)) {
				logger.info("토큰 시간 만료");
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(valid_token);
		     }	
		}
	       
		return gateway.UploadRequest(request_infos ,body ,fileCnt, filename, UserId , BatchId , FileIndex);
	}
	
	@PostMapping("/gateway/api-proxy")
	public ResponseEntity<Map<String, Object>>apiProxy(@CookieValue(value = "SID", required = false) String sessionId,
            @RequestBody ProxyRequest proxyRequest,
            HttpServletRequest request){
		logger.info("sid :" + sessionId);
			Map<String, Object> result =new HashMap<String, Object>();
			if(
			        proxyRequest.getService() == null ||
			        proxyRequest.getEndpoint() == null ||
			        proxyRequest.getMethod() == null) {
				result.put("code", 400);
				result.put("msg", "요청 데이터 누락");
				result.put("data", "null");
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
			}

			
		return gateway.FowordRequest(sessionId, proxyRequest,request);
	}

	@PostMapping(value="/gateway/multipart-proxy",
			consumes = MediaType.MULTIPART_FORM_DATA_VALUE
	)
	public ResponseEntity<Map<String, Object>> multipartProxy(
			@CookieValue(value = "SID", required = false) String sessionId,
			@RequestHeader("X-Proxy-Service") String service,
			@RequestHeader("X-Proxy-Endpoint") String endpoint,
			@RequestHeader("X-Proxy-Method") String method,
			@RequestPart("data") MultipartFile data,
			@RequestPart("profileImage") MultipartFile profileImage,
			HttpServletRequest request) {
		ProxyRequest proxyRequest = new ProxyRequest();
		proxyRequest.setService(service);
		proxyRequest.setEndpoint(endpoint);
		proxyRequest.setMethod(method);
        logger.info("data :" + data);
        logger.info("profileImage :" + profileImage);
		return gateway.forwardMultipartRequest(
				sessionId, proxyRequest, data, profileImage, request);
	}
	

	
	@GetMapping("/acccheck")
	public ResponseEntity<Map<String , Object>> accesscheck(HttpServletRequest request){
		Map<String, Object> result =new HashMap<String, Object>();
		       result =token.access_check(request);
			logger.info("토큰 결과 :" + result);
			if(result.get("code").equals(401)) {
				logger.info("토큰 시간 만료");
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
			}
			logger.info("토큰 인증 완료");
			result.put("resultcode", 200);
			result.put("resultmsg", true);
			
			return ResponseEntity.status(HttpStatus.OK).body(result);
	}
	
	@GetMapping("/valid-accesstoken")
	public ResponseEntity<Map<String, Object>> validtoken(HttpServletRequest req, @RequestParam("id") String id) {
		logger.info("헤더 auth 토큰 데이터 확인");
		logger.info("token : " + req.getHeader("Authorization"));
		Map<String, Object> result_data = new HashMap<String, Object>();
		result_data = token.ValidToken(req.getHeader("Authorization").toString(), id);
		if (req.getHeader("Authorization").toString().equals("")) {
			logger.info("사용자 인증 실패 토큰이 존재하지 않습니다");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
		}

		if (result_data.get("resultcode").equals(403)) {
			logger.info("요청한 데이터와 서버 데이터가 맞지 않습니다");
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result_data);
		}

		return ResponseEntity.ok().body(result_data);
	}

}
