package com.blogapp.services.impl;

import java.awt.print.Pageable;
import java.util.Date;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.blogapp.bo.Response;
import com.blogapp.bo.SignupBO;
import com.blogapp.bo.UserBO;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.constants.SMSTYPE;
import com.blogapp.dto.EmailData;
import com.blogapp.entity.Roles;
import com.blogapp.entity.Users;
import com.blogapp.exception.BlogAppException;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.repository.RoleRepository;
import com.blogapp.repository.UserBasicDetailsRepo;
import com.blogapp.repository.UsersRepository;
import com.blogapp.security.JwtTokenHelper;
import com.blogapp.service.UsersService;
import com.blogapp.utility.Utils;

import jakarta.transaction.Transactional;


@Service
public class UsersServiceImp implements UsersService{

    private final BCryptPasswordEncoder passwordEncoder_1;
	
	@Autowired
	private UsersRepository userRepo;
	
	@Autowired
	private PasswordEncoder passwordEncoder; 
	
	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserDetailsService userDetailsService;

	@Autowired
	private JwtTokenHelper jwtTokenHelper;
	
	@Autowired
	private RoleRepository roleRepo;
	
	@Autowired
	private UserBasicDetailsRepo userBasicDetailsRepo;
	
	@Autowired
	private KafkaClientProducerServiceImpl kafkaClientProducerServiceImpl;

    UsersServiceImp(BCryptPasswordEncoder passwordEncoder_1) {
        this.passwordEncoder_1 = passwordEncoder_1;
    }
	
    //only Admin can call this method
	@Override
	public void addUser(UserBO userBO) throws Exception {
		Users checkEmail = userRepo.findByEmail(userBO.getEmail());
		if(null != checkEmail) {
			throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Email already exists");
		}
		Users checkMobile = userRepo.findByMobile(userBO.getMobile());
		if (null != checkMobile) {
			throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Mobile already exists");
		}
		
		Users user = new Users();
		user.setPassword(passwordEncoder.encode(userBO.getPassword()));
		user.setEnableLogin(true);
		user.setOtp(Utils.generateRandomNumber(6));
		user.setOtpVerifyStatus(true);
		user.setFirstName(userBO.getFirstName());
		user.setLastName(userBO.getLastName());
		user.setEmail(userBO.getEmail());
		user.setMobile(userBO.getMobile());
		user.setStatus(true);
		user.setBirthdate(userBO.getBirthDate());
		user.setGender(userBO.getGender());
		user.setDeviceId(userBO.getDeviceId());
		user.setDeviceInfo(userBO.getDeviceInfo());
		
		Roles role = roleRepo.findById(userBO.getRole().getRoleId()).orElseThrow(
				() -> new ResourceNotFoundException(ErrorConstants.NOT_FOUND.toString(), "Role Not Found"));
		user.setRole(role);
		userRepo.save(user);
	}

	@Override
	public Users getUsersById(UUID userId) throws Exception {
		return userRepo.findById(userId).orElseThrow(
				() -> new ResourceNotFoundException(ErrorConstants.NOT_FOUND.toString(), "User Not Found"));
	}

	@Override
	public Users getLoggedInUser() throws Exception {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return (Users) auth.getPrincipal();
	}

	//Admin login / User login
	@Override
	public Users userLogin(UserBO userBO) throws Exception {
		Users checkUser = userRepo.findByEmail(userBO.getEmail());
		if (checkUser == null) {
			throw new BlogAppException(ErrorConstants.INVALID.toString(), "Username or Password incorrect");
		}
		//manual password validation
//		if (!passwordEncoder.matches(userBO.getPassword(), checkUser.getPassword())) {
//			throw new BlogAppException(ErrorConstants.INVALID.toString(), "Username or Password incorrect");
//		}
		if (!checkUser.isStatus()) {
			throw new BlogAppException(ErrorConstants.INVALID.toString(), "Account is not active");
		}
		
		Roles role = checkUser.getRole();
		if (!role.getName().equalsIgnoreCase("USER")) {
		    throw new BlogAppException("INVALID", "This account is not allowed to login.");
		}

		//using spring security password validation
		authenticationManager
			.authenticate(new UsernamePasswordAuthenticationToken(userBO.getEmail(), userBO.getPassword()));
		//Load user details and generate JWT access token
		UserDetails userDetails = userDetailsService.loadUserByUsername(checkUser.getEmail());
		String generateToken = jwtTokenHelper.generateToken(userDetails);
		checkUser.setSessionToken(generateToken);
		
		//Generate Refresh token
		String refreshTokenString = jwtTokenHelper.generateRefreshToken(userDetails);
		checkUser.setRefreshToken(refreshTokenString);
		
		if (null != userBO.getDeviceId() && !userBO.getDeviceId().isEmpty()) {
			checkUser.setDeviceId(userBO.getDeviceId());
			checkUser.setDeviceInfo(userBO.getDeviceInfo());
			userRepo.save(checkUser);
		}
		return checkUser;
	}
	

	//update admin details and admin can update user details(exp: deactive the user account)
	@Override
	public void updateUserProfile(UUID uuid, UserBO userBO) throws Exception {
		// TODO Auto-generated method stub	
	}
	
	
	//2)OTP verified → JWT token created → logged in successfully
//	@Override
//	public Users buyerLogin(UserBO userBO) throws Exception {
//		// TODO Auto-generated method stub
//		return null;
//	}

	//change admin/user password
	@Override
	public Users changePassword(UserBO userBO) throws Exception {
	    // Get currently logged-in user from SecurityContext
	    Users loggedInUser = getLoggedInUser(); 

	    // Load fresh from DB (optional, but safe)
	    Users user = getUsersById(loggedInUser.getUserId());

	    // Verify existing (old) password
	    if (!passwordEncoder.matches(userBO.getPassword(), user.getPassword())) {
	        throw new BlogAppException(ErrorConstants.INVALID.toString(),"Existing password does not match");
	    }
	    // Validate new password
	    if (userBO.getNewPassword() == null || userBO.getNewPassword().isEmpty()) {
	        throw new BlogAppException(ErrorConstants.INVALID.toString(),"New password is required");
	    }

	    //add more validation for password: length, special chars, etc.

	    // Save new password (hashed)
	    user.setPassword(passwordEncoder.encode(userBO.getNewPassword()));
	    userRepo.save(user);

	    // Option B: If you want new JWT immediately:
	    UsernamePasswordAuthenticationToken authToken =
	            new UsernamePasswordAuthenticationToken(user.getEmail(), userBO.getNewPassword());
	    authenticationManager.authenticate(authToken);

	    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
	    String generateToken = jwtTokenHelper.generateToken(userDetails);
	    user.setSessionToken(generateToken);
	    return user;
	}


	//update users details
	@Override
	public void updateProfile(UserBO userBO) throws Exception {
	    Users loggedInUser = getLoggedInUser(); // current user from JWT

	    if (userBO.getMobile() != null &&!userBO.getMobile().equalsIgnoreCase(loggedInUser.getMobile())) {
	        Users checkMobile = userRepo.findByMobile(userBO.getMobile());
	        if (checkMobile != null) {
	            throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Mobile number already exists.");
	        }
	    }

	    if (userBO.getEmail() != null &&
	        !userBO.getEmail().equalsIgnoreCase(loggedInUser.getEmail())) {

	        Users checkEmail = userRepo.findByEmail(userBO.getEmail());
	        if (checkEmail != null) {
	            throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Email already exists.");
	        }
	    }

	    loggedInUser.setFirstName(userBO.getFirstName());
	    loggedInUser.setLastName(userBO.getLastName());
	    loggedInUser.setMobile(userBO.getMobile());
	    loggedInUser.setEmail(userBO.getEmail());
	    // loggedInUser.setBirthDate(userBO.getBirthDate());
	    // loggedInUser.setGender(userBO.getGender());

	    userRepo.save(loggedInUser);
	}


	@Override
	public Response getUsers(String searchBy, Pageable pageable) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String generateAccessToken(String username, String password) {
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
		UserDetails userDetails = userDetailsService.loadUserByUsername(username);
		return jwtTokenHelper.generateToken(userDetails);
	}

	//1)OTP generated & sent
	@Override
	public void appUserLogin(UserBO userBo) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Users verifyOtp(UserBO userBo) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void resendOtpMobile(Users users) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void deleteUser(UUID userId) throws Exception {
	    Users loggedInUser = getLoggedInUser();

	    if (!loggedInUser.getUserId().equals(userId)) {
	        // Optional: allow admin to delete others
	        if (!loggedInUser.getRole().getName().equalsIgnoreCase("ADMIN")) {
	            throw new BlogAppException("FORBIDDEN", "You are not allowed to delete this user");
	        }
	    }

	    Users existingUser = userRepo.findById(userId).orElseThrow(
	            () -> new ResourceNotFoundException("NOT_FOUND", "User not found OR Something Went Wrong"));

	    userRepo.delete(existingUser);
	}


	@Transactional(rollbackOn = {Exception.class, BlogAppException.class})
	@Override
	public void signUpUser(SignupBO signupBO) throws Exception {
		
		Users checkEmail = userRepo.findByEmail(signupBO.getEmail());
		if (null != checkEmail) {
			throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Email already exists");
		}
		
		Users checkMobile = userRepo.findByMobile(signupBO.getMobile());
		if (null != checkMobile) {
			throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Mobile already exists");
		}
		
		Users user = new Users();
		user.setFirstName(signupBO.getFirstName());
		user.setLastName(signupBO.getLastName());
		user.setUserName(signupBO.getUserName());
		user.setEmail(signupBO.getEmail());
		user.setMobile(signupBO.getMobile());
		user.setBirthdate(signupBO.getBirthDate());
		user.setGender(signupBO.getGender());
		user.setPassword(passwordEncoder.encode(signupBO.getPassword()));
		user.setStatus(true);
		user.setEnableLogin(true);
		
		Roles role = roleRepo.findByName("USER");
		if (role == null) {
			throw new BlogAppException(ErrorConstants.NOT_FOUND.toString(), "Role not Found");
		}
		user.setRole(role);
		
		Users savedUser = userRepo.save(user);
		
		String registrationType = SMSTYPE.USER_REGISTRATION_SUCCESS.toString();
		
		if (savedUser.getEmail() != null && !savedUser.getEmail().isEmpty()) {
			EmailData emailData = new EmailData();
			emailData.setEmail(savedUser.getEmail());
			emailData.setToName(savedUser.getFirstName());
			emailData.setEmailType(registrationType);
			
			kafkaClientProducerServiceImpl.sendMail(emailData);
		}
		
//		if (savedUser.getMobile() != null && !savedUser.getMobile().isEmpty()) {
//			kafkaClientProducerServiceImpl.sendSMS(savedUser.getMobile(), registrationType, "", "");
//			kafkaClientProducerServiceImpl.sendNotification(savedUser.getDeviceId(), registrationType, "", "");
//		}
	}

	@Override
	public Response getUsers(String searchBy, Pageable pageable, Boolean status) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void changeUserStatus(UUID userId) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void addCommentToUser(UUID userId, String comment) throws Exception {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	@Transactional
	public void requestPasswordReset(UserBO userBO) throws Exception {

	    boolean isEmailInput =
	            userBO.getEmail() != null && !userBO.getEmail().isEmpty();

	    boolean isMobileInput =
	            userBO.getMobile() != null && !userBO.getMobile().isEmpty();

	    if (!isEmailInput && !isMobileInput) {
	        throw new BlogAppException(
	                ErrorConstants.INVALID.toString(),
	                "Email or Mobile is required"
	        );
	    }

	    String input = isEmailInput ? userBO.getEmail() : userBO.getMobile();

	    Users user = userRepo.findByEmailOrMobile(input, input);
	    if (user == null) {
	        throw new BlogAppException(
	                ErrorConstants.NOT_FOUND.toString(),
	                "User not found"
	        );
	    }

	    if (!user.isStatus()) {
	        throw new BlogAppException(
	                ErrorConstants.INVALID.toString(),
	                "Account is not active"
	        );
	    }

	    if (!user.isEnableLogin()) {
	        throw new BlogAppException(
	                ErrorConstants.INVALID.toString(),
	                "Login disabled for this account"
	        );
	    }

	    if (!"USER".equalsIgnoreCase(user.getRole().getName())) {
	        throw new BlogAppException(
	                ErrorConstants.INVALID.toString(),
	                "Password reset not allowed for this role"
	        );
	    }

	    // Generate OTP
	    String otp = String.format("%04d", new Random().nextInt(10000));

	    user.setOtp(otp);
	    user.setOtpVerifyStatus(false);
	    user.setOtpTime(new Date());
	    userRepo.save(user);

	    // SEND BASED ON USER INPUT ONLY

	    if (isEmailInput) {
	        EmailData emailData = new EmailData();
	        emailData.setEmail(user.getEmail());
	        emailData.setToName(user.getFirstName());
	        emailData.setOtp(Integer.parseInt(otp));
	        emailData.setEmailType(SMSTYPE.FORGOT_PASSWORD_OTP.toString());

	        kafkaClientProducerServiceImpl.sendMail(emailData);
	    }

	    if (isMobileInput) {
	        kafkaClientProducerServiceImpl.sendSMS(
	                user.getMobile(),
	                SMSTYPE.FORGOT_PASSWORD_OTP.toString(),
	                otp,
	                ""
	        );
	    }
	}


	@Override
	public void resetPassword(UserBO userBO) throws Exception {

	    // Find user again by email or mobile
	    Users user = null;

	    if (userBO.getEmail() != null && !userBO.getEmail().isEmpty()) {
	        user = userRepo.findByEmail(userBO.getEmail());
	    } else if (userBO.getMobile() != null && !userBO.getMobile().isEmpty()) {
	        user = userRepo.findByMobile(userBO.getMobile());
	    }

	    if (user == null) {
	        throw new BlogAppException("INVALID", "Invalid OTP or user info");
	    }

	    // Check OTP match
	    if (user.getOtp() == null || !user.getOtp().equals(userBO.getOtp())) {
	        throw new BlogAppException(ErrorConstants.INVALID.toString(), "Invalid OTP");
	    }

	    // Check OTP expiry (e.g., 10 or 15 mins)
	    long now = new Date().getTime();
	    long sentTime = user.getOtpTime() != null ? user.getOtpTime().getTime() : 0L;
	    long diffMinutes = (now - sentTime) / (1000 * 60);

	    if (diffMinutes > 15) { // OTP valid for 15 minutes
	        throw new BlogAppException(ErrorConstants.INVALID.toString(), "OTP has expired");
	    }

	    // Validate new password 
	    if (userBO.getNewPassword() == null || userBO.getNewPassword().isEmpty()) {
	        throw new BlogAppException(ErrorConstants.INVALID.toString(), "New password is required");
	    }

	    // Update password
	    user.setPassword(passwordEncoder.encode(userBO.getNewPassword()));

	    // Clear OTP fields
	    user.setOtp(null);
	    user.setOtpVerifyStatus(true);
	    user.setOtpTime(null);

	    userRepo.save(user);
	}
}
