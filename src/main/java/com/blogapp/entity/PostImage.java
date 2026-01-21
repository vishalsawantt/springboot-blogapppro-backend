package com.blogapp.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "post_image", indexes = {
		@Index(name = "post_created_by", columnList = "created_by"),
		@Index(name = "post_last_modified_by", columnList = "last_modified_by")})
public class PostImage extends Auditable<UUID> implements Serializable{
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "image_id")
	private UUID imageId;
	
	@JsonIgnore
	@ManyToOne(targetEntity = Post.class)
	@JoinColumn(name = "post_id")
	private Post post;
	
	@Column(name = "image", length = 255, nullable = false)
	private String image;
	
	@Column(name = "original_image", length = 255, nullable = true)
	private String originalImage;
	
	@Transient
	private String encodedImage;
	
	@Column(name = "view_sequence_id", nullable = true)
	private Integer viewSequenceId;
}
