package com.blogapp.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blogapp.entity.Post;
import com.blogapp.entity.PostImage;

public interface PostMideaRepository extends JpaRepository<PostImage, UUID>{
	
	 // Get all images of a post
    List<PostImage> findByPost(Post post);

    // Get images ordered 
    List<PostImage> findByPostOrderByViewSequenceIdAsc(Post post);

    // Delete all images of a post
    @Modifying
    @Query("DELETE FROM PostImage pi WHERE pi.post = :post")
    void deleteByPost(@Param("post") Post post);
}
