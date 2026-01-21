package com.blogapp.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.entity.Post;
import com.blogapp.service.PostServices;

@RestController
@RequestMapping("${url.prefix}/post")
public class PostController {
	
	@Autowired
	private PostServices postServices;
	
	
	/*Add post*/
	//@PreAuthorize("permitAll()")
	@PreAuthorize("@permissionEvaluator.checkPermission('POST', 'ADD')")
	@PostMapping
	public ResponseEntity<Response> addPost(@RequestBody Post newPost) throws Exception{
		postServices.addPost(newPost);
		Response response = new Response();
		response.setStatus(ErrorConstants.SUCCESS.toString());
		response.setMessage("post added sucessfully");
		return ResponseEntity.ok(response);
	}
	
	/*Update post*/
    @PreAuthorize("@permissionEvaluator.checkPermission('POST', 'UPDATE')")
    @PutMapping("/{postId}")
    public ResponseEntity<Response> updatePost(@PathVariable UUID postId, @RequestBody Post post) throws Exception{
    	postServices.updatePost(postId, post);
    	Response response = new Response();
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Post updated successfully");
        return ResponseEntity.ok(response);
    }
    
    /*get post*/
    @GetMapping("/{postId}")
    public ResponseEntity<Response> getPostById(@PathVariable UUID postId) throws Exception{
        Response response = new Response();
        response.setResult(postServices.getPostById(postId));
        response.setMessage("post details");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
    
    /*List post with pagination*/
    //@PreAuthorize("@permissionEvaluator.checkPermission('POST', 'LIST')")
//    @GetMapping("/list")
//    public ResponseEntity<Response> listProduct(@RequestParam(value = "searchBy", required = false) String searchBy,                                         
//                                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
//                                                @RequestParam(value = "toDate", required = false)
//                                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
//                                                @SortDefault(sort = "createdDate", direction = Sort.Direction.DESC)
//                                                @PageableDefault(size = 10,page = 0) final Pageable pageable) throws Exception{
//        Response response = postServices.getPosts(searchBy, null, pageable, fromDate, toDate);
//        response.setMessage("Post list");
//        response.setStatus(ErrorConstants.SUCCESS.toString());
//        return ResponseEntity.ok(response);
//    }
    
    @GetMapping("/list")
    public ResponseEntity<Response> listPosts(
            @RequestParam(required = false) String searchBy,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @PageableDefault(
            	    size = 10,
            	    sort = "created_date",
            	    direction = Sort.Direction.DESC
            	)
            	Pageable pageable

    ) throws Exception {

        Response response = postServices.getPosts(
                searchBy,
                userId,
                pageable,
                fromDate,
                toDate
        );

        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Post list");
        return ResponseEntity.ok(response);
    }

   
    //Delete Product
    @DeleteMapping("/delete/{postId}")
    public ResponseEntity<Response> deletePost(@PathVariable UUID postId) throws Exception{
    	postServices.deletePost(postId);
        Response response = new Response();
        response.setMessage("Post Removed successfully");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
    
    //Get Post By userId
    @GetMapping("/user-post/{userId}")
    public ResponseEntity<Response> getProductsByUser(@PathVariable UUID userId,
            @PageableDefault(size = 10, page = 0) Pageable pageable) throws Exception {
        
        Response response = postServices.getMyPosts(userId, pageable);
        response.setMessage("post for user " + userId);
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
	
}
