package com.blogapp.exception.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;

public class GlobalExceptionHandler {
	
	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response> globalExceptionHandler(Exception ex){
        logger.error("Global Exception Handler", ex);
        Response response = new Response();
        response.setStatus(ErrorConstants.INVALID.toString());
        response.setMessage("Internal Server Error.");
        return new ResponseEntity<Response>(response, HttpStatus.CONFLICT);
    }
}
