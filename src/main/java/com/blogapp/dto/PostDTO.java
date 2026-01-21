package com.blogapp.dto;

import java.util.Date;
import java.util.UUID;

public interface PostDTO {
	UUID getPostId();

	String getTitle();

	String getContent();

	String getTags();

	Boolean getStatus();

	String getImage();

	Long getOrderCount();

	Date getLastModifiedDate();

	Date getChangeStatusDate();
	
	Long likeCount();
	
    Boolean likedByMe();
}
