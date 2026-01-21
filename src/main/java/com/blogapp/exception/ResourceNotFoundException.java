package com.blogapp.exception;

import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceNotFoundException extends Exception{

	@Serial
    private static final long serialVersionUID = 2087358158824919573L;

    private String errorCode;
    private String message;

    public ResourceNotFoundException(String errorCode, String message){
        this.errorCode = errorCode;
        this.message = message;
    }

    public ResourceNotFoundException(String message) {
    	
    }
}
