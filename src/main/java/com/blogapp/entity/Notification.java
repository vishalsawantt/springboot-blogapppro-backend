package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import com.blogapp.constants.NotificationType;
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
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.type.SqlTypes;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "no_created_by", columnList = "created_by"),
        @Index(name = "no_last_modified_by", columnList = "last_modified_by"),
        @Index(name = "no_reference_id", columnList = "reference_id")})
public class Notification extends Auditable<UUID> implements Serializable {
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	private UUID notificationId;
	
	@NotEmpty(message = "Title is required")
	@Size(min = 3, max = 100, message = "Title should be min 3 and max 100 characters")
	@Column(name = "title", columnDefinition = "TEXT", nullable = true)
	private String title;
	
	@NotEmpty(message = "Description is required")
	@Size(min = 3, max = 500, message = "Description should be min 3 and max 500 characters")
	@Column(name = "description", columnDefinition = "TEXT", nullable = true)
	private String description;
	
	@Column(name = "image", nullable = true)
	private String image;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = true)
	private NotificationType notificationType;
	
	@Column(name = "is_read", columnDefinition = "BOOLEAN DEFAULT FALSE")
	private boolean isRead;
	
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "reference_id", nullable = true)
	private UUID referenceId;
	
	@JsonBackReference
	@ManyToOne(targetEntity = Users.class)
	@JoinColumn(name = "user_id", nullable = false)
	private Users users;
}
