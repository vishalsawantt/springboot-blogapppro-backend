package com.blogapp.dto;

import java.util.Date;
import java.util.UUID;

import com.blogapp.entity.Roles;

public interface UserDTO {
	
	UUID getUserId();
	
	String getFirstName();
	
	String getLastName();
	
	String getEmail();
	
	String getMobile();
	
	Boolean getEnableLogin();
	
	Boolean getStatus();
	
	Date getDisableDate();
	
	Date getCreatedDate();
	
	Roles getRole();
	
	String getRoleName();
	
	Date getBirthDate();
	
	Date getOtpTime();
}
