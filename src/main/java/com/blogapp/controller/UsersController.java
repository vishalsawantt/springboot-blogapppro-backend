package com.blogapp.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blogapp.bo.Response;
import com.blogapp.bo.SignupBO;
import com.blogapp.bo.UserBO;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.service.UsersService;

@RestController
@RequestMapping("${url.prefix}/user")
public class UsersController {
	
	@Autowired
	private UsersService userService;
	
	@PostMapping("/sign-up")
	public ResponseEntity<Response> signUp(@RequestBody SignupBO signupBO) throws Exception {
		userService.signUpUser(signupBO);
		Response response = new Response();
		response.setStatus(ErrorConstants.SUCCESS.toString());
		response.setMessage("Account Created Successfully");
		return ResponseEntity.ok(response);	
	}
	
	@PostMapping("/login")
	public ResponseEntity<Response> useerLogin(@RequestBody UserBO userBO) throws Exception {
		Response response = new Response();
		response.setStatus(ErrorConstants.SUCCESS.toString());
		response.setMessage("Logged In Successfully");
		response.setResult(userService.userLogin(userBO));
		return ResponseEntity.ok(response);
	}
	
	@DeleteMapping("/{userId}")
	public ResponseEntity<Response> deleteUser(@PathVariable UUID userId) throws Exception {
	    userService.deleteUser(userId);
	    Response response = new Response();
	    response.setStatus(ErrorConstants.SUCCESS.toString());
	    response.setMessage("User deleted successfully");
	    return ResponseEntity.ok(response);
	}
	
	@PutMapping("/updateProfile")
	public ResponseEntity<Response> updateUserProfile(@RequestBody UserBO userBO) throws Exception {
		userService.updateProfile(userBO);
		Response response = new Response();
		response.setStatus(ErrorConstants.SUCCESS.toString());
		response.setMessage("Profile Update Sucessfully");
		return ResponseEntity.ok(response);
	}
	
	@PostMapping("/forgot-password")
	public ResponseEntity<Response> forgotPassword(@RequestBody UserBO userBO) throws Exception {
		System.out.println("Forgot password API hit");
	    userService.requestPasswordReset(userBO);
	    Response response = new Response();
	    response.setStatus(ErrorConstants.SUCCESS.toString());
	    response.setMessage("If an account exists with this email/mobile, an OTP has been sent.");
	    return ResponseEntity.ok(response);
	}
	
	@PostMapping("/reset-password")
	public ResponseEntity<Response> resetPassword(@RequestBody UserBO userBO) throws Exception {
	    userService.resetPassword(userBO);
	    Response response = new Response();
	    response.setStatus(ErrorConstants.SUCCESS.toString());
	    response.setMessage("Password reset successfully");
	    return ResponseEntity.ok(response);
	}
	
	@PutMapping("/change-password")
    public ResponseEntity<Response>changePassword(@RequestBody UserBO userBO) throws Exception{
        Response response = new Response();
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Password changed successfully");
        response.setResult(userService.changePassword(userBO));
        return ResponseEntity.ok(response);
    }
}
