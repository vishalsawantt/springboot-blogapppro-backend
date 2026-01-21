package com.blogapp.repository;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.blogapp.dto.PostDTO;
import com.blogapp.entity.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID>{
	
//	@Query(
//		    value = """
//		        SELECT p.*
//		        FROM posts p
//		        WHERE
//		            (:searchBy IS NULL 
//		            OR p.post_title ILIKE CONCAT('%', :searchBy, '%')
//		            OR p.post_content ILIKE CONCAT('%', :searchBy, '%')
//		            OR p.post_tags ILIKE CONCAT('%', :searchBy, '%')
//		            )
//		            AND (:userId IS NULL OR p.user_id = CAST(:userId AS VARCHAR))
//		            AND p.created_date >= :fromDate
//		            AND p.created_date <= :toDate
//		        ORDER BY p.created_date DESC
//		        """,
//		    countQuery = """
//		        SELECT COUNT(*)
//		        FROM posts p
//		        WHERE
//		            (:searchBy IS NULL OR p.post_title ILIKE CONCAT('%', :searchBy, '%'))
//		            AND (:userId IS NULL OR p.user_id = CAST(:userId AS VARCHAR))
//		            AND p.created_date >= :fromDate
//		            AND p.created_date <= :toDate
//		        """,
//		    nativeQuery = true
//		)
//		Page<Post> getPosts(
//		        @Param("searchBy") String searchBy,
//		        @Param("userId") UUID userId,
//		        Pageable pageable,
//		        @Param("fromDate") LocalDateTime fromDate,
//		        @Param("toDate") LocalDateTime toDate
//		);
	
	@Query(
		    value = """
		        SELECT p.*
		        FROM posts p
		        WHERE
		            (:searchBy IS NULL 
		             OR p.post_title ILIKE CONCAT('%', :searchBy, '%')
		             OR p.post_content ILIKE CONCAT('%', :searchBy, '%')
		             OR p.post_tags ILIKE CONCAT('%', :searchBy, '%')
		            )
		            AND (:excludeUserId IS NULL OR p.user_id <> CAST(:excludeUserId AS VARCHAR))
		            AND p.created_date >= :fromDate
		            AND p.created_date <= :toDate
		        ORDER BY p.created_date DESC
		        """,
		    countQuery = """
		        SELECT COUNT(*)
		        FROM posts p
		        WHERE
		            (:searchBy IS NULL 
		             OR p.post_title ILIKE CONCAT('%', :searchBy, '%')
		             OR p.post_content ILIKE CONCAT('%', :searchBy, '%')
		             OR p.post_tags ILIKE CONCAT('%', :searchBy, '%')
		            )
		            AND (:excludeUserId IS NULL OR p.user_id <> CAST(:excludeUserId AS VARCHAR))
		            AND p.created_date >= :fromDate
		            AND p.created_date <= :toDate
		        """,
		    nativeQuery = true
		)
		Page<Post> getPosts(
		        @Param("searchBy") String searchBy,
		        @Param("excludeUserId") UUID excludeUserId,
		        Pageable pageable,
		        @Param("fromDate") LocalDateTime fromDate,
		        @Param("toDate") LocalDateTime toDate
		);

	
	@Query("""
		    SELECT 
		        p.postId AS postId,
		        p.title AS title,
		        p.content AS content,
		        p.tags AS tags,
		        p.status AS status,
		        pi.image AS image,
		        p.createdDate AS createdDate,
		        p.lastModifiedDate AS lastModifiedDate
		    FROM Post p
		    LEFT JOIN PostImage pi 
		        ON pi.post = p
		    WHERE
		        p.user.userId = :userId
		        AND pi.viewSequenceId = (
		            SELECT MIN(pi2.viewSequenceId)
		            FROM PostImage pi2
		            WHERE pi2.post = p
		        )
		""")
		Page<PostDTO> getPostsByUserId(
		        @Param("userId") UUID userId,
		        Pageable pageable
		);
	
	Page<Post> findByUser_UserId(UUID userId, Pageable pageable);


}
