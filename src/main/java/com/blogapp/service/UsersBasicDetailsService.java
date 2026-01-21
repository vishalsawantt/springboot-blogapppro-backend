package com.blogapp.service;

import org.springframework.data.domain.Pageable;

import com.blogapp.bo.Response;
import com.blogapp.entity.UserBasicDetails;

public interface UsersBasicDetailsService {
	void userBasicRegistration(UserBasicDetails userBasicDetails) throws Exception;
	
	Response getUserBasicDetails(Pageable pageable) throws Exception;
}
