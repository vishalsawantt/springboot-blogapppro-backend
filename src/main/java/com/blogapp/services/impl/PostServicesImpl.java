package com.blogapp.services.impl;

import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.dto.PostDTO;
import com.blogapp.entity.Post;
import com.blogapp.entity.PostImage;
import com.blogapp.entity.Users;
import com.blogapp.exception.BlogAppException;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.repository.LikeRepository;
import com.blogapp.repository.NotificationRepository;
import com.blogapp.repository.PostMideaRepository;
import com.blogapp.repository.PostRepository;
import com.blogapp.service.PostServices;
import com.blogapp.service.UsersService;
import com.blogapp.utility.CloudinaryFileUtility;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import jakarta.transaction.Transactional;

@Service
public class PostServicesImpl implements PostServices{
	
	@Autowired
	private UsersService usersService;
	
	@Autowired
	private PostRepository postRepository;
	
	@Autowired
	private CloudinaryFileUtility cloudinaryFileUtility;
	
	@Autowired
	private PostMideaRepository postMideaRepository;
	
	@Autowired
	private LikeRepository likeRepository;
	
	@Autowired
	private NotificationRepository notificationRepository;

	@Transactional(rollbackOn = {Exception.class, BlogAppException.class})
	@Override
	public void addPost(Post post) throws Exception {
		if(post.getPostImages() == null || post.getPostImages().size() < 1) {
			throw new BlogAppException(ErrorConstants.INVALID.toString(), "Please add at least 1 post image");
		}
		
		Users user = usersService.getLoggedInUser();

		post.setUser(user);
		
		if (post.getStatus() == null) {
			post.setStatus(true);
		}
		post.setChangeStatusDate(new Date(System.currentTimeMillis()));

		post = postRepository.save(post);
		
		int viewSequence = 1;
		for (PostImage postImage : post.getPostImages()) {
			postImage.setViewSequenceId(viewSequence++);
			if (null != postImage.getImage() && !postImage.getImage().isEmpty()
				&& null != postImage.getEncodedImage() && !postImage.getEncodedImage().isEmpty()) {
					
					String fileExt = postImage.getImage().substring(postImage.getImage().lastIndexOf('.'));
					if (fileExt.contains("heic") || fileExt.contains("heif")) {
						throw new BlogAppException(ErrorConstants.INVALID.toString(), 
								"HEIC/HEIF images are not allowed. Please disable 'High Efficiency' mode in your camera settings");
					}
					
					postImage.setImage(
							cloudinaryFileUtility.uploadCompressedEncodedFiletoCloudinary(postImage.getEncodedImage(), postImage.getImage()));
					postImage.setOriginalImage(
							cloudinaryFileUtility.uploadOriginalEncodedFileToCloudinary(postImage.getEncodedImage(), postImage.getImage()));

				}
				postImage.setPost(post);
				postMideaRepository.save(postImage);
		}
	}

	
	@Override
	@Transactional(rollbackOn = {Exception.class, BlogAppException.class})
	public void updatePost(UUID postId, Post post) throws Exception {
		Post exiPost = getPostById(postId);
		
//		if (post.getPostImages() == null || post.getPostImages().size() <1) {
//			throw new BlogAppException(ErrorConstants.INVALID.toString(), "Please add at least 1 product images.");
//		}
		
		exiPost.setTitle(post.getTitle());
		exiPost.setContent(post.getContent());
		exiPost.setTags(post.getTags());
		
		postRepository.save(exiPost);
//		List<PostImage> existingImages = postMideaRepository.findByPost(exiPost);
		
//		int viewsequence = existingImages.stream()
//				.mapToInt(ei -> ei.getViewSequenceId())
//				.max()
//				.orElse(0);
						//		for (PostImage postImage : post.getPostImages()) {
						//			if (postImage.getEncodedImage() != null && !postImage.getEncodedImage().isEmpty()) {
						//				postImage.setViewSequenceId(++viewsequence);
						//				String fileExt = postImage.getImage().substring(postImage.getImage().lastIndexOf('.'));
						//				if(fileExt.contains("heic") || fileExt.contains("heif")) {
						//					throw new BlogAppException(ErrorConstants.INVALID.toString(),
						//							"HEIC/HEIF images are not allowed. Please disable 'High Efficiency' mode in your camera settings");
						//				}
						//				postImage.setImage(
						//						cloudinaryFileUtility.uploadCompressedEncodedFiletoCloudinary(postImage.getEncodedImage(), postImage.getImage()));
						//				postImage.setOriginalImage(
						//						cloudinaryFileUtility.uploadOriginalEncodedFileToCloudinary(postImage.getEncodedImage(), postImage.getImage()));
						//				postImage.setPost(exiPost);
						//				postMideaRepository.save(postImage);
						//			}
						//		}
//		for (PostImage postImage : post.getPostImages()) {
//
//		    if (postImage.getImageId() == null &&
//		        postImage.getEncodedImage() != null &&
//		        !postImage.getEncodedImage().isEmpty()) {
//
//		    	viewsequence++;
//
//		        String fileExt = postImage.getImage()
//		                .substring(postImage.getImage().lastIndexOf('.') + 1);
//
//		        if (fileExt.equalsIgnoreCase("heic") || fileExt.equalsIgnoreCase("heif")) {
//		            throw new BlogAppException(ErrorConstants.INVALID.toString(),
//		                    "HEIC/HEIF images are not allowed");
//		        }
//
//		        String compressedUrl =
//		                cloudinaryFileUtility.uploadCompressedEncodedFiletoCloudinary(
//		                        postImage.getEncodedImage(), postImage.getImage());
//
//		        String originalUrl =
//		                cloudinaryFileUtility.uploadOriginalEncodedFileToCloudinary(
//		                        postImage.getEncodedImage(), postImage.getImage());
//
//		        postImage.setViewSequenceId(viewsequence);
//		        postImage.setImage(compressedUrl);
//		        postImage.setOriginalImage(originalUrl);
//		        postImage.setPost(exiPost);
//
//		        postMideaRepository.save(postImage);
//		    }
//		}
	}

	
	@Override
	public Post getPostById(UUID postId) throws Exception {
		Post post = postRepository.findById(postId).orElseThrow(
				() -> new ResourceNotFoundException(ErrorConstants.NOT_FOUND.toString(), "Post not found"));
		List<PostImage> imageList = postMideaRepository.findByPostOrderByViewSequenceIdAsc(post);
		
		if (imageList != null && !imageList.isEmpty()) {
	        post.setPostImages(imageList);
	    }
		return post;
	}
	
//	@Override
//	public Response getPosts(String searchBy,UUID userId,Pageable pageable,LocalDate fromDate,LocalDate toDate) throws Exception {
//
//		LocalDateTime fromDateTime = fromDate != null
//		        ? fromDate.atStartOfDay()
//		        : LocalDateTime.of(1970, 1, 1, 0, 0);
//
//		LocalDateTime toDateTime = toDate != null
//		        ? toDate.atTime(LocalTime.MAX)
//		        : LocalDateTime.now();
//
//	    Page<Post> page = postRepository.getPosts(searchBy, userId, pageable, fromDateTime, toDateTime);
//
//	    page.getContent().forEach(post -> {
//	        post.setUserName(post.getUser().getFirstName());
//
//	        List<PostImage> images = postMideaRepository.findByPost(post);
//	        if (!images.isEmpty()) {
//	            post.setPostImages(images);
//	        }
//	    });
//
//	    Response response = new Response();
//	    response.setResult(page.getContent());
//	    response.setListCount(page.getTotalElements());
//	    return response;
//	}

	@Override
	public Response getPosts(
	        String searchBy,
	        UUID userId,   
	        Pageable pageable,
	        LocalDate fromDate,
	        LocalDate toDate) throws Exception {

	    Users loggedInUser = usersService.getLoggedInUser();

	    LocalDateTime fromDateTime = fromDate != null
	            ? fromDate.atStartOfDay()
	            : LocalDateTime.of(1970, 1, 1, 0, 0);

	    LocalDateTime toDateTime = toDate != null
	            ? toDate.atTime(LocalTime.MAX)
	            : LocalDateTime.now();

	    Page<Post> page = postRepository.getPosts(
	            searchBy,
	            loggedInUser.getUserId(),
	            pageable,
	            fromDateTime,
	            toDateTime
	    );

	    page.getContent().forEach(post -> {
	        post.setUserName(post.getUser().getFirstName());

	        List<PostImage> images = postMideaRepository.findByPost(post);
	        if (!images.isEmpty()) {
	            post.setPostImages(images);
	        }
	        
	        long likeCount = likeRepository.countByPost(post);
	        post.setLikeCount(likeCount);
	        
	        boolean likedByMe = likeRepository.existsByPostAndLikedBy(post, loggedInUser);
	        post.setLikedByMe(likedByMe);
	    });

	    Response response = new Response();
	    response.setResult(page.getContent());
	    response.setListCount(page.getTotalElements());
	    return response;
	}

//	@Override
//	public void deletePost(UUID postId) throws Exception {
//		Post post = postRepository.findById(postId).orElseThrow(
//				() -> new ResourceNotFoundException(ErrorConstants.NOT_FOUND.toString(), "Post Not Found"));
//		if (postRepository.existsById(postId))
//	}
	
	@Transactional
	@Override
	public void deletePost(UUID postId) throws Exception {

	    Users loggedInUser = usersService.getLoggedInUser();

	    Post post = postRepository.findById(postId)
	            .orElseThrow(() -> new ResourceNotFoundException(
	                    ErrorConstants.NOT_FOUND.toString(),
	                    "Post not found"
	            ));

	    // 🔐 Ownership check ONLY
	    if (!post.getUser().getUserId().equals(loggedInUser.getUserId())) {
	        throw new BlogAppException(
	                ErrorConstants.UNAUTHORIZED.toString(),
	                "You can delete only your own post"
	        );
	    }

	    //  Delete likes (from ALL users)
	    likeRepository.deleteByPost(post);

	    //  Delete notifications related to this post
	    notificationRepository.deleteByReferenceId(post.getPostId());

	    //  Delete post images
	    List<PostImage> images = postMideaRepository.findByPost(post);
	    if (!images.isEmpty()) {
	        postMideaRepository.deleteAll(images);
	    }

	    // 🗑 Delete post itself (title, content, everything)
	    postRepository.delete(post);
	}


	@Override
	public void deletePostImage(UUID postImageId) throws Exception {
		// TODO Auto-generated method stub
		
	}


//	@Override
//	public Response getMyPosts(UUID userId,Pageable pageable) throws Exception {
//
//	    Users user = usersService.getLoggedInUser(); // JWT based
//
//	    Page<PostDTO> page = postRepository.getPostsByUserId(
//	            user.getUserId(),
//	            pageable
//	    );
//
//	    Response response = new Response();
//	    response.setResult(page.getContent());
//	    response.setListCount(page.getTotalElements());
//	    return response;
//	}
		
	@Override
	public Response getMyPosts(UUID userId, Pageable pageable) throws Exception {

	    Users loggedInUser = usersService.getLoggedInUser();

	    Page<Post> page = postRepository.findByUser_UserId(userId, pageable);

	    page.getContent().forEach(post -> {

	        post.setUserName(post.getUser().getFirstName());

	        List<PostImage> images = postMideaRepository.findByPost(post);
	        if (!images.isEmpty()) {
	            post.setPostImages(images);
	        }

	        long likeCount = likeRepository.countByPost(post);
	        post.setLikeCount(likeCount);

	        boolean likedByMe =
	                likeRepository.existsByPostAndLikedBy(post, loggedInUser);
	        post.setLikedByMe(likedByMe);
	    });

	    Response response = new Response();
	    response.setResult(page.getContent());
	    response.setListCount(page.getTotalElements());
	    return response;
	}
}
