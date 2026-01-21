package com.blogapp.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.dto.LikedUserDTO;
import com.blogapp.entity.Users;
import com.blogapp.service.LikeServices;

@RestController
@RequestMapping("${url.prefix}/likes")
public class LikeController {
	
	@Autowired
	private LikeServices likeServices;
	
	@PreAuthorize("@permissionEvaluator.checkPermission('POST', 'UPDATE')")
    @PostMapping("/{postId}")
    public ResponseEntity<Response> likePost(@PathVariable UUID postId) throws Exception {
		likeServices.likePost(postId);
        Response response = new Response();
        response.setMessage("Post liked");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("@permissionEvaluator.checkPermission('POST', 'UPDATE')")
    @DeleteMapping("/{postId}")
    public ResponseEntity<Response> unlikePost(@PathVariable UUID postId) throws Exception {
    	likeServices.unlikePost(postId);
        Response response = new Response();
        response.setMessage("Post unliked");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
    
    @PreAuthorize("@permissionEvaluator.checkPermission('POST', 'LIST')")
    @GetMapping("/{postId}")
    public ResponseEntity<Response> getLikeCount(@PathVariable UUID postId) throws Exception {
        long count = likeServices.getLikeCount(postId);
        Response response = new Response();
        response.setMessage("Like count fetched successfully");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setResult(count);
        return ResponseEntity.ok(response);
    }
    
    // list users who liked a post
//    @PreAuthorize("@permissionEvaluator.checkPermission('POST', 'LIST')")
//    @GetMapping("/{postId}/users")
//    public ResponseEntity<Response> getUsersWhoLiked(
//            @PathVariable UUID postId,
//            @PageableDefault(size = 10, page = 0) Pageable pageable) throws Exception {
//
//        Response response = likeServices.getUsersWhoLiked(postId, pageable);
//        response.setStatus(ErrorConstants.SUCCESS.toString());
//        response.setMessage("Users who liked the post");
//        return ResponseEntity.ok(response);
//    }
    
    @GetMapping("/liked-users/{postId}")
    public ResponseEntity<Response> getLikedUsers(
            @PathVariable UUID postId,
            @PageableDefault(size = 10, page = 0) Pageable pageable) throws Exception {

        Response response = likeServices.getLikedUsers(postId, pageable);
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Users who liked the post");
        return ResponseEntity.ok(response);
    }

}
