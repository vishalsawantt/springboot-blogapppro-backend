package com.blogapp.exception;

import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BlogAppException extends Exception {

	@Serial
	private static final long serialVersionUID = 1722861300261102783L;
	
	private String errorCode;
	private String message;
	private String uniqueNo;
	
	public BlogAppException(String errorCode, String message, String uniqueNo) {
		super();	
		this.errorCode = errorCode;
		this.message = message;
		this.uniqueNo = uniqueNo;
	}
	
	public BlogAppException(String errorCode, String message) {
		super();
		this.errorCode = errorCode;
		this.message = message;
	}
}
