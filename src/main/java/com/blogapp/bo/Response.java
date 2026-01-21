package com.blogapp.bo;

import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Response implements Serializable{

	private static final long serialVersionUID = -3950353431699451863L;
	
	private String status;
	
	private String message;
	
	private Object result;
	
	private Long listCount;
	
	private String appVersion;
	
	private String buildVersion;
	
	private Integer totalPages;
	
	private long TotalElements;
	
	// Constructor for status and message only
	public Response(String status, String message) {
		this.status=status;
		this.message=message;
	}
	
	// Default constructor. Used when you want to create an empty object first, and then set values later using setters.
	public Response() {
		
	}
	
	// Constructor with status, message, and result. Used when you want to return a message along with actual data (like a user, post, or list).
	public Response(String status, String message, Object result) {
        this.status = status;
        this.message = message;
        this.result = result;
    }
}
