package com.blogapp.services.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.blogapp.bo.Response;
import com.blogapp.constants.NotificationType;
import com.blogapp.dto.LikedUserDTO;
import com.blogapp.entity.Notification;
import com.blogapp.entity.Post;
import com.blogapp.entity.PostImage;
import com.blogapp.entity.PostLike;
import com.blogapp.entity.Users;
import com.blogapp.repository.LikeRepository;
import com.blogapp.repository.NotificationRepository;
import com.blogapp.repository.PostMideaRepository;
import com.blogapp.repository.UsersRepository;
import com.blogapp.service.FirebasePushService;
import com.blogapp.service.LikeServices;
import com.blogapp.service.NotificationServices;
import com.blogapp.service.PostServices;
import com.blogapp.service.UsersService;

import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServicesImpl implements LikeServices{

	@Autowired
	private LikeRepository likeRepository;
	
	@Autowired
	private PostServices postServices;
	
	@Autowired
	private UsersService usersService;
	
	@Autowired
	private NotificationServices notificationServices;
	
	@Autowired
	private PostMideaRepository postMideaRepository;
	
	@Autowired
	private FirebasePushService firebasePushService;

	
	@Transactional
	@Override
	public void likePost(UUID postId) throws Exception {
		Users currentUsers = usersService.getLoggedInUser();
		Post post = postServices.getPostById(postId);
		
		// Prevent duplicate like
		if (likeRepository.existsByPostAndLikedBy(post, currentUsers)) {
			return;
		}
		
		// Save like
		PostLike like = new PostLike();
		like.setPost(post);
		like.setLikedBy(currentUsers);
		likeRepository.save(like);
		
		String postImageUrl = null;
		List<PostImage> images = postMideaRepository.findByPostOrderByViewSequenceIdAsc(post);
		
		if (!images.isEmpty()) {
			postImageUrl = images.get(0).getImage();
		}
		
		// Send notification ONLY if user likes someone else's post
		if (!post.getUser().getUserId().equals(currentUsers.getUserId())) {

		    Notification notification = Notification.builder()
		            .title("New Like")
		            .description(currentUsers.getFirstName() + " liked your post")
		            .notificationType(NotificationType.LIKE)
		            .referenceId(post.getPostId())
		            .image(postImageUrl)
		            .isRead(false)
		            .users(post.getUser())
		            .build();

		    notificationServices.addNotification(notification);

		    // SEND PUSH 
		    firebasePushService.sendPush(
		        post.getUser().getDeviceId(),   // USER A TOKEN
		        "New Like",
		        currentUsers.getFirstName() + " liked your post",
		        Map.of(
		            "type", "LIKE",
		            "referenceId", post.getPostId().toString()
		        )
		    );
		}

	}

	@Transactional
	@Override
	public void unlikePost(UUID postId) throws Exception {
		Users currenUsers = usersService.getLoggedInUser();
		Post post = postServices.getPostById(postId);
		likeRepository.deleteByPostAndLikedBy(post, currenUsers);
	}

	@Override
	public long getLikeCount(UUID postId) throws Exception {
		Post post = postServices.getPostById(postId);
		return likeRepository.countByPost(post);
	}

//	@Override
//	public Response getUsersWhoLiked(UUID postId, Pageable pageable) throws Exception {
//
//	    Post post = postServices.getPostById(postId);
//
//	    Page<PostLike> page = likeRepository.findAllByPost(post, pageable);
//
//	    // Extract only users (not PostLike entity)
//	    List<Users> users = page.getContent()
//	            .stream()
//	            .map(PostLike::getLikedBy)
//	            .toList();
//
//	    Response response = new Response();
//	    response.setResult(users);
//	    response.setListCount(page.getTotalElements());
//	    return response;
//	}
	
	@Override
	public Response getLikedUsers(UUID postId, Pageable pageable) throws Exception {

	    Page<LikedUserDTO> page = likeRepository.findLikedUsers(postId, pageable);

	    Response response = new Response();
	    response.setResult(page.getContent());
	    response.setListCount(page.getTotalElements());
	    return response;
	}


}
