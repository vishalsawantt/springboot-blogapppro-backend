package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.blogapp.constants.Gender;
import com.blogapp.constants.Role;
import com.blogapp.validators.ValidationPatterns;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "users", indexes = {
		@Index(name = "usr_created_by", columnList = "created_by"),
		@Index(name = "usr_last_modofied_by", columnList = "last_modified_by")})
public class Users extends Auditable<UUID> implements Serializable, UserDetails{
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "user_id", updatable = false, nullable = false)
	private UUID userId;
	
	@Column(name = "first_name", length = 500, nullable = false)//nullable = false → means the column is NOT NULL (Hibernate will generate the DDL with NOT NULL constraint).
	private String firstName;
	
	@Column(name = "last_name" , length = 500, nullable = true)
	private String lastName;
	
	@Column(name = "user_name", length = 500, nullable = true)
	private String userName;
	
	@Pattern(regexp = ValidationPatterns.EMAIL, message = "Email is invalid", flags = Pattern.Flag.CASE_INSENSITIVE)
	@Size(min = 10, max = 50, message = "Email should be min 10 and max 50 characters")
	@Column(name = "email", length = 50, nullable = true, unique = false)
	private String email;
	
	@Column(name = "mobile", length = 20, nullable = true, unique = false)//nullable = true → means the column can contain NULL values in the database.
	private String mobile;
	
	@Column(name = "gender", length = 20, nullable = true)
	@Enumerated(EnumType.STRING)
	private Gender gender;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "birth_date", nullable = true)
	private Date birthdate;
	
	@Column(name = "enable_login",columnDefinition = "BOOLEAN DEFAULT TRUE")
	private boolean enableLogin;
	
	@Column(name = "status", columnDefinition = "BOOLEAN DEFAULT TRUE")
	private boolean status;
	
	@JsonIgnore
	@Column(name = "password", length = 255, nullable = true)
	private String password;
	
	@Column(name = "otp", length = 6, nullable = true)
	private String otp;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "otp_time", nullable = true)
	private Date otpTime;
	
	@Column(name = "otp_verify_status", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private boolean otpVerifyStatus;
	
	@ManyToOne(targetEntity = Roles.class)
	@JoinColumn(name = "role_id", nullable = false)
	private Roles role;
	
	@Column(name = "device_id", length = 255, nullable = true)
	private String deviceId;
	
	@Column(name = "device_info", length = 255, nullable = true)
	private String deviceInfo;
	
	@Column(name = "disable_date")
	private Date disableDate;
	
	@Column(name = "otp_session_id", length = 100)
	private String otp_session_id;
	
	@Transient
	private String sessionToken;
	
	@Transient
	private String refreshToken;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_login")
	private Date lastLogin;
	
	public Users() {}
	
	public Users(UUID userId, String firstName, String lastName, String email, String mobile, Roles role) {
		super();
		this.userId=userId;
		this.firstName=firstName;
		this.lastName=lastName;
		this.email=email;
		this.role=role;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		SimpleGrantedAuthority simpleGrantedAuthority = new SimpleGrantedAuthority(role.getName());
		List<SimpleGrantedAuthority> authorities = new ArrayList<>();
		authorities.add(simpleGrantedAuthority);
		return authorities;
	}

	@Override
	public String getPassword() {
		return this.password;
	}

	@Override
	public String getUsername() {
		return (getRole().getName().equals(Role.USER.toString())) ? email : mobile;
	}
	
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}
	
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}
	
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
	
	@Override
	public boolean isEnabled() {
		return status;
	}
}
