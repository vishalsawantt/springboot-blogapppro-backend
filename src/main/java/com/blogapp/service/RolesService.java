package com.blogapp.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

import com.blogapp.bo.Response;
import com.blogapp.entity.Roles;

public interface RolesService {
	
	void addRole(Roles roles) throws Exception; // optional if you want dynamic role creation
	
    void updateRole(UUID roleId, Roles roles) throws Exception; // optional
    
    Roles getRoleById(UUID roleId) throws Exception; 
    
    List<Roles> getActiveRoles() throws Exception; 
    
    Response getRoles(Pageable pageable) throws Exception; // optional for admin page
    
    void deleteRole(UUID roleId) throws Exception; // optional
    
    List<String> getModuleList() throws Exception;
}
