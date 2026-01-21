package com.blogapp.service;

import java.awt.print.Pageable;
import java.util.UUID;

import com.blogapp.bo.Response;
import com.blogapp.bo.SignupBO;
import com.blogapp.bo.UserBO;
import com.blogapp.entity.Users;

public interface UsersService {
	
	Users getUsersById(UUID userId) throws Exception;
	
	Users getLoggedInUser() throws Exception;
	
	Users userLogin(UserBO userBO) throws Exception;
	
	void requestPasswordReset(UserBO userBO) throws Exception;
	
	void resetPassword(UserBO userBO) throws Exception;
	
	void addUser(UserBO userBO) throws Exception;
	
	Users changePassword(UserBO userBO) throws Exception;
	
	void updateUserProfile(UUID uuid, UserBO userBO) throws Exception;
	
	void updateProfile(UserBO userBO) throws Exception; //admin
	
	Response getUsers(String searchBy, Pageable pageable) throws Exception; //admin
	
	//Users userLogin(UserBO userBO) throws Exception;
		
	String generateAccessToken(String username, String password) throws Exception;
	
	void appUserLogin(UserBO userBo) throws Exception;
	
	Users verifyOtp(UserBO userBo) throws Exception;
	
	void resendOtpMobile(Users users) throws Exception;
	
	void deleteUser(UUID userId) throws Exception;
	
	void signUpUser(SignupBO signupBo) throws Exception;
	
	Response getUsers(String searchBy, Pageable pageable, Boolean status) throws Exception; //admin
	
	void changeUserStatus(UUID userId) throws Exception;
	
	void addCommentToUser(UUID userId, String comment) throws Exception;	
	
}
