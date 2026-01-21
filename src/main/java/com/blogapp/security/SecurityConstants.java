package com.blogapp.security;

public class SecurityConstants {

    public static final String SECRET = "jwtTokenKey";

    //request skips authentication
    public static final String[] GET_ALLOWED_URL = {"/v1/file/**", 
    												"/v1/content/latest/**",
    												"/",
    												"/actuator/health", 
    												"/actuator/info", 
    												"/v1/favourite/**", 
    												"/actuator/metrics/jvm.memory.used",
    												"/v1/subscription/type/**"};

    public static final String[] ALLOWED_URL = {"/v1/user/app/login",
    											"/v1/post/list", 
    											"/v1/notification/list",
    											"/v1/email-subscription", 
    											"/v1/kafka-client/*",
    											"/v1/post/user-post",
            
									            "/v1/user/login",  
									            "/v1/user/app/verifyOtp",
									            "/v1/user/resend-otp",
									            "/v1/user/sign-up",
									            "/v1/user/forgot-password",
									            "/v1/user/reset-password",
									            "/v1/notification"
          
    };

}
