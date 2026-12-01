package com.pets.platform.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.util.MultiValueMap;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pets.platform.Gateway.Services_Url;
import com.pets.platform.dto.ProxyRequest;
import com.pets.platform.exception.CustomException;
import com.pets.platform.exception.ErrorCode;
import com.pets.platform.redis.Redis_Service;
import com.pets.platform.util.MultipartInputStreamFileResource;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
@Service
public class Gateway_Services {
	
	private Logger logger = LoggerFactory.getLogger(this.getClass()); 
	
	private final RestTemplate restTemplate;
	private final Services_Url urlmapping; 
	private final Auth_Services auth;
	
    public Gateway_Services(RestTemplate restTemplate ,Services_Url urlmapping ,Auth_Services auth) {
        this.restTemplate = restTemplate;
        this.urlmapping = urlmapping;
        this.auth = auth;
    }
    
    public ResponseEntity<Map<String, Object>>UploadCommit(ProxyRequest proxyRequest){
    	Map<String, Object> Response = new HashMap<>();
    	
    	return ResponseEntity.status(HttpStatus.OK).body(Response);
    	
    }
    
    public ResponseEntity<Map<String, Object>>UploadRequest(ProxyRequest proxyRequest, 
    		InputStream body, String fileCnt ,String filename, String UserId, String BatchId, int index) {
    	      	Map<String, Object> Response = new HashMap<>();
    	      	MultiValueMap<String, Object> multipartRequest = new LinkedMultiValueMap<>();
    	      	String FileIndex="";
	        	logger.info("요청 path :" + proxyRequest.getEndpoint());
	        	logger.info("서비스 :" + proxyRequest.getService());
	        	logger.info("body :" + proxyRequest.getBody());
	        	logger.info("파일 갯수 :" + fileCnt);
	        	String baseUrl =urlmapping.getUrl(proxyRequest.getService());
	        	String fullUrl = baseUrl+proxyRequest.getEndpoint();
	        	String fileName = filename;
	        	FileIndex = String.valueOf(index); 
	        	HttpMethod method = HttpMethod.valueOf(proxyRequest.getMethod().toUpperCase());
	        	
    	      try {
    	    	  final int count; //final을 붙인 이유 : 한 번 저장된 값을 수정안되게 하기 위해서
    	    	  /*
    	    	  try {
    	    		  count= (fileCnt != null) ? Integer.parseInt(fileCnt.trim()) : 1;
    	    		  logger.info("파일 전체 카운트 :" + count);
    	    	  }catch(NumberFormatException e) {
    	    		  logger.error("업로드 파라미터 에러 발생 :" + e);
    	    		  throw new CustomException(ErrorCode.INVALID_PARAMETER);
    	    	  }
    	    	  */
    	            try{
    	            	if(fileCnt.equals("1")) {
    	            		 logger.info("단일 파일 업로드");
    	                    HttpHeaders headers = new HttpHeaders();
    	                    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
    	                    headers.add("X-Filename", URLEncoder.encode(fileName, StandardCharsets.UTF_8));
    	                    headers.add("X-Index", FileIndex);
    	                    headers.add("X-Total-Count", fileCnt);
    	                    headers.add("X-Is-Last", "true");
    	                    headers.add("X-Batch-Id", "null");
    	                    headers.add("X-UserId", UserId);

    	                    InputStreamResource stream = new InputStreamResource(body) {
    	                        @Override public long contentLength() { return -1; }  // 모르면 chunked
    	                        @Override public String getFilename() { return fileName; }
    	                    };
    	                    logger.info("inputstream :" + stream.getFilename());
    	                    HttpEntity<InputStreamResource> req = new HttpEntity<>(stream, headers);
    	           
            	            ResponseEntity<String> upstream =
            	                    restTemplate.exchange(fullUrl, method, req, String.class);
            	            logger.info("업로드 서버 요청 결과 :" +upstream.getBody() );
    	            	}else {
    	            			logger.info("다중 파일 업로드");
    	            			  HttpHeaders headers = new HttpHeaders();
    	            			  try {
      	    	                    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
      	    	                    headers.add("X-Filename", URLEncoder.encode(fileName, StandardCharsets.UTF_8));
      	    	                    headers.add("X-Index", FileIndex);
      	    	                    headers.add("X-Total-Count", fileCnt);
      	    	                    headers.add("X-Is-Last", "true");
      	    	                    headers.add("X-Batch-Id", BatchId);
      	    	                    headers.add("X-UserId", UserId);

      	    	                    InputStreamResource stream = new InputStreamResource(body) {
      	    	                        @Override public long contentLength() { return -1; }  // 모르면 chunked
      	    	                        @Override public String getFilename() { return fileName; }
      	    	                    };
      	    	                    logger.info("inputstream :" + stream.getFilename());
      	    	                    HttpEntity<InputStreamResource> req = new HttpEntity<>(stream, headers);
      	    	           
      	            	            ResponseEntity<Void> upstream =
      	            	                    restTemplate.exchange(fullUrl, method, req, Void.class);
      	            	            logger.info("업로드 서버 요청 결과 :" +upstream.getBody() );
    	            			  }catch(ResourceAccessException e) {
    	              	        	logger.error("연결 실패 :" + e);
    	            	        	Response.put("code", 502);
    	            	        	Response.put("error", e.getMessage());
    	            	            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
    	            			  }

    	            		
    	            		
    	            	}
    	            }catch (HttpStatusCodeException e) {
        	        	logger.error("http 프로토콜 에러 발생 :" + e);
        	        	Response.put("code", e.getRawStatusCode());
        	        	Response.put("msg", e.getResponseBodyAsString());
        	        	Response.put("data", "null");
        	            return ResponseEntity.status(e.getStatusCode()).body(Response);
        	        } catch(ResourceAccessException e) {
        	        	logger.error("연결 실패 :" + e);
        	        	Response.put("code", 502);
        	        	Response.put("error", e.getMessage());
        	            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
        	        	
        	        }catch (Exception e) {
        	        	logger.error("gateway 에러 발생 :" + e);
        	        	Response.put("code", 502);
        	        	Response.put("error", e.getMessage());
        	            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
        	        }
    	            
    	             	            
    	            //HttpEntity<InputStreamResource> forwardRequest = new HttpEntity<>(fileStream, headers);

    	            // 업로드 서버 호출
    	            /*
    	            ResponseEntity<String> upstream =
    	                    restTemplate.exchange(targetUrl, targetMethod, forwardRequest, String.class);
    	                    */
    	        	
    	            /*
    	            ObjectMapper objectMapper = new ObjectMapper();
    	            String jsonBody = objectMapper.writeValueAsString(proxyRequest.getBody());
    	            
    	            HttpHeaders jsonHeaders = new HttpHeaders();
    	            jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
    	            HttpEntity<String> jsonPart = new HttpEntity<>(jsonBody, jsonHeaders);
    	            */
    	      }catch (HttpStatusCodeException e) {
    	        	logger.error("http 프로토콜 에러 발생 :" + e);
    	        	Response.put("code", e.getRawStatusCode());
    	        	Response.put("msg", e.getResponseBodyAsString());
    	        	Response.put("data", "null");
    	            return ResponseEntity.status(e.getStatusCode()).body(Response);
    	        } catch(ResourceAccessException e) {
    	        	logger.error("연결 실패 :" + e);
    	        	logger.error("gateway 에러 발생 :" + e);
    	        	Response.put("code", 502);
    	        	Response.put("error", e.getMessage());
    	            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
    	        	
    	        }catch (Exception e) {
    	        	logger.error("gateway 에러 발생 :" + e);
    	        	Response.put("code", 502);
    	        	Response.put("error", e.getMessage());
    	            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
    	        }
    	/*
    	try {

        	logger.info("요청 path 및 method :" + proxyRequest.getEndpoint());
        	logger.info("서비스 :" + proxyRequest.getService());
        	logger.info("body :" + proxyRequest.getBody());
        	logger.info("files : "+ files.get(0));
        	String baseUrl =urlmapping.getUrl(proxyRequest.getService());
        	String fullUrl = baseUrl+proxyRequest.getEndpoint();
        	HttpMethod method = HttpMethod.valueOf(proxyRequest.getMethod().toUpperCase());
            
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonBody = objectMapper.writeValueAsString(proxyRequest.getBody());
            
            HttpHeaders jsonHeaders = new HttpHeaders();
            jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> jsonPart = new HttpEntity<>(jsonBody, jsonHeaders);
            multipartRequest.add("uploadInfo", jsonPart);
            
            
            for (MultipartFile file : files) {
            	String contentType = file.getContentType();
                HttpHeaders fileHeaders = new HttpHeaders();
                fileHeaders.setContentType(MediaType.parseMediaType(contentType));
                logger.info("타입 :" + file.getContentType());
                HttpEntity<Resource> filePart = new HttpEntity<>(
                    new MultipartInputStreamFileResource(file.getInputStream(), file.getOriginalFilename(), file.getSize()),
                    fileHeaders
                );
                logger.info("타입 :" + filePart);
                multipartRequest.add("uploadFile", filePart);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> entity =
                    new HttpEntity<>(multipartRequest, headers);
            ResponseEntity<String> result = new RestTemplate().exchange(
                    fullUrl,
                    method,
                    entity,
                    String.class
                );

                String body = result.getBody();
                logger.info("응답 구조: " + body);

                Response.put("code", result.getStatusCodeValue());
                Response.put("msg", "성공");
                Response.put("data", body);
                return ResponseEntity.status(result.getStatusCode()).body(Response);
                
            
    	}catch (HttpStatusCodeException e) {
        	logger.error("http 프로토콜 에러 발생 :" + e);
        	Response.put("code", e.getRawStatusCode());
        	Response.put("msg", e.getResponseBodyAsString());
        	Response.put("data", "null");
            return ResponseEntity.status(e.getStatusCode()).body(Response);
        } catch (Exception e) {
        	logger.error("gateway 에러 발생 :" + e);
        	Response.put("code", 502);
        	Response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
        }
    	
    	*/
    	//return ResponseEntity.status(HttpStatus.OK).body(Response);
			return null;
    }
    
    public ResponseEntity<Map<String, Object>>FowordRequest(String sessionId,
            ProxyRequest proxyRequest,
            HttpServletRequest request){


    	logger.info("아니 ");
    	Map<String, Object> authInfo = auth.validateSession(sessionId);
    	
        String userId = String.valueOf(authInfo.get("userId"));
        String accessToken = authInfo.get("accessToken") != null
                ? String.valueOf(authInfo.get("accessToken"))
                : null;

        logger.info("최종 사용자 userId : {}", userId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-User-Id", userId);
    	Map<String, Object> Response = new HashMap<>();
    	logger.info("요청 path 및 method :" + proxyRequest.getEndpoint());
    	logger.info("서비스 :" + proxyRequest.getService());
    	logger.info("body :" + proxyRequest.getBody());
    	HttpEntity<?> entity = null;

    	
    	String baseUrl =urlmapping.getUrl(proxyRequest.getService());
    	String fullUrl = baseUrl+proxyRequest.getEndpoint();
    	HttpMethod method = HttpMethod.valueOf(proxyRequest.getMethod().toUpperCase());
    	
    	if(method == HttpMethod.GET) {
    		UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(fullUrl);
    		 Map<String, Object> params = proxyRequest.getBody();
    	    // ✅ body가 null이거나 비어 있으면 그냥 queryParam 없이 GET
    	    if (params != null && !params.isEmpty()) {
    	        for (Map.Entry<String, Object> e : params.entrySet()) {
    	            if (e.getValue() != null) {
    	                builder.queryParam(e.getKey(), e.getValue());
    	            }
    	        }
    	    }
    	    fullUrl = builder.build().encode().toUriString();
    	    logger.info("fullurl :" + fullUrl);
    	    entity = new HttpEntity<>(headers);
    	    
    		
    	}else {
            headers.setContentType(MediaType.APPLICATION_JSON);
            entity = new HttpEntity<>(proxyRequest.getBody(), headers);
    	}

    	
        try {

            ResponseEntity<String> result = restTemplate.exchange(
                    fullUrl, method, entity, String.class);
        	String body = result.getBody();
        	logger.info("응답 구조 : " + body);

        	ObjectMapper mapper = new ObjectMapper();

        	Object parsed;

        	if (body.trim().startsWith("[")) {
        	    // JSON Array로 시작
        	    List<Map<String, Object>> list = mapper.readValue(
        	        body,
        	        new TypeReference<List<Map<String, Object>>>() {}
        	    );
        	    parsed = list;
        	    Response.put("code", 200);
        	    Response.put("msg", "요청 완료");
        	    Response.put("data", list);
        	} else if (body.trim().startsWith("{")) {
        	    // JSON Object로 시작
        	    Map<String, Object> map = mapper.readValue(
        	        body,
        	        new TypeReference<Map<String, Object>>() {}
        	    );
        	    parsed = map;

        	    Response.put("code", 200);
        	    Response.put("succode", map.get("succode"));
        	    Response.put("msg", "요청 완료");
        	    Response.put("data", map.get("data"));
        	} else {
        	    throw new RuntimeException("지원하지 않는 JSON 형식");
        	}
        	
        }catch (HttpStatusCodeException e) {
        	logger.error("http 프로토콜 에러 발생 :" + e);
        	Response.put("code", e.getRawStatusCode());
        	Response.put("msg", e.getResponseBodyAsString());
        	Response.put("data", "null");
            return ResponseEntity.status(e.getStatusCode()).body(Response);
        }
        catch (Exception e) {
        	logger.error("gateway 에러 발생 :" + e);
        	Response.put("code", 502);
        	Response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Response);
        }
    	
	return ResponseEntity.status(HttpStatus.OK).body(Response);
	    	
	    }

    public ResponseEntity<Map<String, Object>> forwardMultipartRequest(
            String sessionId, ProxyRequest proxyRequest,
            MultipartFile data, MultipartFile profileImage, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> authInfo = auth.validateSession(sessionId);
            logger.info("검증 성공");
            String userId = String.valueOf(authInfo.get("userId"));
            String fullUrl = urlmapping.getUrl(proxyRequest.getService()) + proxyRequest.getEndpoint();
            HttpMethod method = HttpMethod.valueOf(proxyRequest.getMethod().toUpperCase());
            MultiValueMap<String, Object> multipartBody = new LinkedMultiValueMap<>();

            HttpHeaders dataHeaders = new HttpHeaders();
            dataHeaders.setContentType(MediaType.APPLICATION_JSON);
            Resource dataResource = new MultipartInputStreamFileResource(
                    data.getInputStream(), data.getOriginalFilename(), data.getSize());
            multipartBody.add("data", new HttpEntity<>(dataResource, dataHeaders));

            HttpHeaders imageHeaders = new HttpHeaders();
            if (profileImage.getContentType() != null) {
                imageHeaders.setContentType(MediaType.parseMediaType(profileImage.getContentType()));
            }
            Resource imageResource = new MultipartInputStreamFileResource(
                    profileImage.getInputStream(), profileImage.getOriginalFilename(), profileImage.getSize());
            multipartBody.add("profileImage", new HttpEntity<>(imageResource, imageHeaders));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("X-User-Id", userId);
            ResponseEntity<String> result = restTemplate.exchange(
                    fullUrl, method, new HttpEntity<>(multipartBody, headers), String.class);

            String body = result.getBody();
            logger.info("요청 결과 :" , body);
            response.put("code", result.getStatusCodeValue());
            response.put("msg", "요청 완료");
            if (body == null || body.isBlank()) {
                response.put("data", null);
            } else if (body.trim().startsWith("[")) {
                response.put("data", new ObjectMapper().readValue(
                        body, new TypeReference<List<Map<String, Object>>>() {}));
            } else if (body.trim().startsWith("{")) {
                Map<String, Object> parsedBody = new ObjectMapper().readValue(
                        body, new TypeReference<Map<String, Object>>() {});
                response.put("succode", parsedBody.get("succode"));
                response.put("data", parsedBody.get("data"));
            } else {
                throw new IllegalStateException("지원하지 않는 JSON 형식");
            }
            return ResponseEntity.status(result.getStatusCode()).body(response);
        } catch (HttpStatusCodeException e) {
            response.put("code", e.getRawStatusCode());
            response.put("msg", e.getResponseBodyAsString());
            response.put("data", "null");
            return ResponseEntity.status(e.getStatusCode()).body(response);
        } catch (Exception e) {
            logger.error("multipart proxy error", e);
            response.put("code", 502);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
        }
    }

}
