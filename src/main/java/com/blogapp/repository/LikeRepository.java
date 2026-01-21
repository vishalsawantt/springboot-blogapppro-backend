package com.blogapp.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blogapp.entity.PostLike;
import com.blogapp.dto.LikedUserDTO;
import com.blogapp.entity.Post;
import com.blogapp.entity.Users;

public interface LikeRepository extends JpaRepository<PostLike, UUID>{
	
	boolean existsByPostAndLikedBy(Post post, Users likedBy);
	
	void deleteByPostAndLikedBy(Post post, Users likedBy);
	
	long countByPost(Post post);
	
    //Page<PostLike> findAllByPost(Post post, Pageable pageable);
	
	void deleteByPost(Post post);

    
    @Query("""
            SELECT 
                u.userId AS userId,
                u.firstName AS firstName,
                u.lastName AS lastName,
                u.email AS email
            FROM PostLike pl
            JOIN pl.likedBy u
            WHERE pl.post.postId = :postId
        """)
        Page<LikedUserDTO> findLikedUsers(@Param("postId") UUID postId, Pageable pageable);

}
