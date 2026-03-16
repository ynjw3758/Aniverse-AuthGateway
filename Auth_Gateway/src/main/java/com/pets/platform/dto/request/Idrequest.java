package com.pets.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Idrequest {
	
    @NotBlank(message = "id는 필수입니다.")
    private String id;
    
    public void setId(String id) {
    	this.id = id;
    }
    
    public String getId() {
    	return id;
    }
    

}
