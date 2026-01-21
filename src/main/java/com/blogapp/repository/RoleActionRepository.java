package com.blogapp.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blogapp.constants.Role;
import com.blogapp.entity.RoleAction;
import com.blogapp.entity.Roles;

public interface RoleActionRepository extends JpaRepository<RoleAction, UUID>{
	
	void deleteByRole(Roles role) throws Exception;
	
	List<RoleAction> findAllByRole(Roles role) throws Exception;
	
	List<RoleAction> findAllByRoleOrderByModule(Roles role) throws Exception;
	
}
