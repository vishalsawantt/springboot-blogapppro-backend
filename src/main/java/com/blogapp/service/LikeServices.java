package com.blogapp.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

import com.blogapp.bo.Response;
import com.blogapp.dto.LikedUserDTO;
import com.blogapp.entity.Users;

public interface LikeServices {
	
	void likePost(UUID postId) throws Exception;

    void unlikePost(UUID postId) throws Exception;

    long getLikeCount(UUID postId) throws Exception;
    
    //Response getUsersWhoLiked(UUID postId, Pageable pageable) throws Exception;
    
    Response getLikedUsers(UUID postId, Pageable pageable) throws Exception;


}
