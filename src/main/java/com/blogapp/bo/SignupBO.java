package com.blogapp.bo;

import java.util.Date;

import com.blogapp.constants.Gender;

import lombok.Data;

@Data
public class SignupBO {
	
	private String firstName;

	private String lastName;
	
	private String userName;

	private String email;

	private String mobile;

	private String roleType;
			
	private Date birthDate;
	
	private Gender gender;
	
	private String password;
}
