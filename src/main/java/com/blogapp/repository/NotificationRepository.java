package com.blogapp.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blogapp.entity.Notification;
import com.blogapp.entity.Users;

public interface NotificationRepository extends JpaRepository<Notification, UUID>{
	
	@Query("SELECT n FROM Notification n " + 
			"WHERE (:searchBy IS NULL OR :searchBy = '' OR n.title ILIKE CONCAT('%', CAST(:searchBy AS text), '%'))")
	Page<Notification> getNotifications(@Param("searchBy") String searchBy, Pageable pageable);
	
	@Query("SELECT n FROM Notification n " +
            "WHERE (:searchBy IS NULL OR :searchBy = '' OR n.title ILIKE CONCAT('%', CAST(:searchBy AS text), '%'))" +
            "AND n.users = :users")
    Page<Notification> getUserNotifications(@Param("searchBy") String searchBy,Users users, Pageable pageable);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.users = :users")
    Long getNotificationCountsByUsers(Users users);
    
 	void deleteByReferenceId(UUID referenceId);
}
