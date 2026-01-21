package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "posts", indexes = {
		@Index(name = "post_created_by", columnList = "created_by"),
		@Index(name = "post_last_modified_by", columnList = "last_modified_by"),
		@Index(name = "post_post_id", columnList = "post_id"),
		@Index(name = "post_status", columnList = "status"),
		@Index(name = "post_title", columnList = "title")})
public class Post extends Auditable<UUID> implements Serializable{

	@Serial
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "post_id")
	private UUID postId;
	
	@NotEmpty(message = "Post title is requird")
	@Size(min = 1, max = 100, message = "Post title should be min 1 and max 100 characters")
	@Column(name = "post_title", length = 100, nullable = false)
	private String title;
	
	@Size(max = 100 ,message = "Post title should be max 100 characters")
	@Column(name = "post_content", length = 100, nullable = true)
	private String content;
	
	@Column(name = "post_tags", length = 50, nullable = true)
	private String tags;
	
	@Column(name = "status", columnDefinition = "BOOLEAN DEFAULT TRUE")
	private Boolean status;
	
	@JsonBackReference
	@ManyToOne(targetEntity = Users.class)
	@JoinColumn(name = "user_id", nullable = false)
	private Users user;
	
	@Transient
	private List<PostImage> postImages;
	
	@Transient
	private String userName;
	
	@Transient
	private String image;
	
	@Column(name = "change_status_date", nullable = false)
	private Date changeStatusDate;
	
	@Transient
	private Long likeCount;

	@Transient
	private Boolean likedByMe;

}
