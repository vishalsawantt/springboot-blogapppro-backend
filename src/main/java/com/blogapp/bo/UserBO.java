package com.blogapp.bo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import com.blogapp.constants.Gender;
import com.blogapp.entity.Roles;

import lombok.Data;

@Data
public class UserBO implements Serializable {

	@Serial
	private static final long serialVersionUID = -301087575311568403L;
	
	private UUID userId;
	
	private String firstName;
	
	private String lastName;

    private String email;

    private String mobile;

    private String photo;

    private String password;

    private String newPassword;

    private String otp;

    private Gender gender;

    private Date birthDate;
    
    //private String organizationName;

    //private String employeeId;

    private boolean status;

    //private String website;

    private String deviceId;

    private String deviceInfo;

    private String sessionToken;

    private String encodedPhoto;

    private Roles role;

    private String registrationNumber;

    private String captcha;

    private String roleName;
}
