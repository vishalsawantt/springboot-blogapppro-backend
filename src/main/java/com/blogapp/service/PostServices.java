package com.blogapp.service;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import com.blogapp.bo.Response;
import com.blogapp.entity.Post;

public interface PostServices {
	void addPost(Post post) throws Exception;
	
	void updatePost(UUID postId, Post post) throws Exception;
	
	Post getPostById(UUID postId) throws Exception;
	    
    void deletePost(UUID postId) throws Exception;
    
    void deletePostImage(UUID postImageId) throws Exception;
    
    Response getPosts(
            String searchBy,
            UUID userId,
            Pageable pageable,
            LocalDate fromDate,
            LocalDate toDate
    ) throws Exception;
    
    Response getMyPosts(UUID userId, Pageable pageable) throws Exception;

}
