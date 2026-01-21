package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.ManyToAny;
import org.hibernate.type.SqlTypes;

import com.blogapp.constants.Modules;
import com.fasterxml.jackson.annotation.JsonBackReference;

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
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "role_action", indexes = {
		@Index(name = "ra_created_by", columnList = "created_by"),
		@Index(name = "ra_last_modified_by", columnList = "last_modified_by")})
public class RoleAction extends Auditable<UUID> implements Serializable{
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "role_action_id")
	private UUID roleActionId;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "module", length = 50, nullable = false)
	private Modules module;
	
	@Column(name = "add_action", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private boolean addAction;
	
	@Column(name = "update_action", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private boolean updateAction;
	
	@Column(name = "list_action", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private boolean listAction;
	
	@Column(name = "delete_action", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private boolean deleteAction;
	
	@JsonBackReference
	@ManyToOne(targetEntity = Roles.class)
	@JoinColumn(name = "role_id", nullable = false)
	private Roles role;
	
}
