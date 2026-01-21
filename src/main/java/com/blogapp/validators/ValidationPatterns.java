package com.blogapp.validators;

public class ValidationPatterns {
	public static final String EMAIL = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
    public static final String MOBILE = "(^$|[0-9]{10})";
    public static final String ZIP_CODE = "(^$|[0-9]{6})";
}
