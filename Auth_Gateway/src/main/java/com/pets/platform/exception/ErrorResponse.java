package com.pets.platform.exception;

import java.time.LocalDateTime;

public class ErrorResponse {
	
	    private int code;
	    private String errorcode;
	    private String message;
	    private LocalDateTime timestamp;
	    
	    public ErrorResponse(int code, String errorcode, String message) {
	        this.code = code;
	        this.errorcode = errorcode;
	        this.message = message;
	        this.timestamp = LocalDateTime.now();
	    }
	    
	    public int getCode() {
	    	return code;
	    }
	    
	    public void setCode(int code) {
	    	this.code = code;
	    }
	    
	    public String getErrorcode() {
	        return errorcode;
	    }

	    public void setErrorcode(String errorcode) {
	        this.errorcode = errorcode;
	    }
	    
	    public void setTimestamp(LocalDateTime timestamp) {
	    	this.timestamp = timestamp;
	    }
	    
	    public LocalDateTime getTimestamp() {
	    	return timestamp;
	    }
	    
	    public void setMessage(String message) {
	    	this.message = message;
	    }
	    
	    public String getMessage() {
	    	return message;
	    }
	
    
}
