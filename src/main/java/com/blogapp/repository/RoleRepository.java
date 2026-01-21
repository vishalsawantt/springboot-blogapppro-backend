package com.blogapp.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blogapp.entity.Roles;

public interface RoleRepository extends JpaRepository<Roles, UUID>{
	
	// Get all active roles
    List<Roles> findAllByStatus(boolean status);

    // Find role by name
    Roles findByName(String name);

    // Pagination of roles (optional for admin panel)
    @Query("SELECT r FROM Roles r")
    Page<Roles> getRoles(Pageable pageable); 

    // Count users by role (optional)
    @Query("SELECT COUNT(u.userId) FROM Users u join Roles r ON u.role.roleId = r.roleId WHERE r.name = :role")
    Long userCount(@Param("role") String role);
}
