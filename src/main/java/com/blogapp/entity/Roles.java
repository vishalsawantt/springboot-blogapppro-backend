package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.sql.SQLType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "roles", indexes = {
		@Index(name = "rol_created_by", columnList = "created_by"),
		@Index(name = "rol_last_modified_by", columnList = "last_modified_by")})
public class Roles extends Auditable<UUID> implements Serializable {
	
	@Serial
	private static final long serialVersionUID = -1671980516379272091L;
	
	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "role_id")
	private UUID roleId;
	
	@Column(name = "name", length = 50, nullable = false, unique = true)
	private String name;
	
	//optional
	@Column(name = "department", length = 50, nullable = true)
	private String department;
	
	//optional
	@Column(name = "description", length = 255, nullable = true)
	private String description;
	
	@Column(name = "status", columnDefinition = "BOOLEAN DEFAULT TRUE")
	private boolean status;
	
	// USER role default for new signups
	@Column(name = "is_default", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private Boolean isDefault;
	
	@OneToMany (mappedBy = "role")
	List<RoleAction> actionList = new ArrayList<RoleAction>();
	
	
}
