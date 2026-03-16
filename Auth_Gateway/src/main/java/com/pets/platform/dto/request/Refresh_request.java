package com.pets.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Refresh_request {
	
    @NotBlank(message = "id는 필수입니다.")
    private String id;
    
    @NotBlank(message = "context는 필수입니다.")
    private String context;
    
    public Refresh_request() {}
    
    public void setId(String id) {
    	this.id = id;
    }
    
    public String getId() {
    	return id;
    }
    
    public void setContext(String context) {
    	this.context = context;
    }
    
    public String getContext() {
    	return context;
    }

}
