package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "userBasicDetails", indexes = {
		@Index(name = "usrbd_created_by", columnList = "created_by"),
		@Index(name = "usrbd_last_modified_by", columnList = "last_modified_by")})
public class UserBasicDetails extends Auditable<UUID> implements Serializable{
	
	@Serial
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "user_basic_details_id", updatable = false, nullable = false)
	private UUID userBasicDetailsId;
	
	@Column(name = "first_name", length = 500, nullable = false)
	private String firstName;
	
	@Column(name = "last_name", length = 500, nullable = true)
	private String lastName;
	
	@Column(name = "mobile", length = 20, nullable = true, unique = false)
	private String mobile;
}
