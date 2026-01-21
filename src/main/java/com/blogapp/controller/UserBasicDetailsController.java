package com.blogapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.entity.UserBasicDetails;
import com.blogapp.service.UsersBasicDetailsService;

@RestController
@RequestMapping("${url.prefix}/user-basic-details")
public class UserBasicDetailsController {
	@Autowired
	private UsersBasicDetailsService userBasicDetailsService;
	
	@PostMapping("/register")
    public ResponseEntity<Response> addUser(@RequestBody UserBasicDetails userBasicDetails) throws Exception {
        userBasicDetailsService.userBasicRegistration(userBasicDetails);
        Response response = new Response();
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("User basic details added Successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<Response> getUserBasicDetails(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws Exception {
             Pageable pageable = PageRequest.of(page, size);
            Response response = userBasicDetailsService.getUserBasicDetails(pageable);
            return ResponseEntity.ok(response);
    }
}
