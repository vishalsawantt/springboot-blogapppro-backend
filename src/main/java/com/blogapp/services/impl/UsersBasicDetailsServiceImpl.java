package com.blogapp.services.impl;

import java.util.List;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.entity.UserBasicDetails;
import com.blogapp.repository.UserBasicDetailsRepo;
import com.blogapp.service.UsersBasicDetailsService;

@Service
public class UsersBasicDetailsServiceImpl implements UsersBasicDetailsService{

	@Autowired
	private UserBasicDetailsRepo userBasicDetailsRepo;
	
	@Override
	public void userBasicRegistration(UserBasicDetails userBasicDetails) throws Exception {
		userBasicDetailsRepo.save(userBasicDetails);
	}

	@Override
	public Response getUserBasicDetails(Pageable pageable) throws Exception {
		Response response = new Response();
        Page<UserBasicDetails> page = userBasicDetailsRepo.findAll(pageable);
        List<UserBasicDetails> userBasicDetailsList = page.getContent();
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("user List");
        response.setResult(userBasicDetailsList);
        response.setListCount(page.getTotalElements());
        return response;
	}
}
