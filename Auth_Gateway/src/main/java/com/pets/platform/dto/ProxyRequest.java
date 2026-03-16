package com.pets.platform.dto;

import java.util.Map;

import lombok.Data;

@Data
public class ProxyRequest {
    private String service;     // ex: "chat"
    private String endpoint;    // ex: "/chatinfo"
    private String method;      // "GET", "POST"
    private Map<String, Object> body; // 요청 파라미터
    
    public ProxyRequest() {}
    
    public void setService(String service) {
    	this.service = service;
    }
    
    public String getService() {
    	return service;
    }
    
    public void setEndpoint(String endpoint) {
    	this.endpoint = endpoint;
    }
    
    public String getEndpoint() {
    	return endpoint;
    }
    
    public void setMethod(String method) {
    	this.method = method;
    }
    
    public String getMethod() {
    	return method;
    }
    
    public void setBody(Map<String, Object> body) {
    	this.body =body;
    }
    
    public Map<String, Object> getBody(){
    	return body;
    }
}

