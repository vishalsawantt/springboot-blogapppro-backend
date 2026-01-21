package com.blogapp.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.entity.Roles;
import com.blogapp.service.RolesService;

@RestController
@RequestMapping("${url.prefix}/role")
public class RoleController {
	
	@Autowired
	RolesService rolesService;
	
	@PostMapping("/add") 
	public ResponseEntity<Response> addRole(@RequestBody Roles roles) throws Exception {
		rolesService.addRole(roles);
		Response response = new Response();
		response.setMessage("Role added successfully");
		response.setStatus(ErrorConstants.SUCCESS.toString());
		return ResponseEntity.ok(response);
	}
	
	@PutMapping("/update/{roleId}")
	public ResponseEntity<Response> updateRole(@PathVariable UUID roleId, @RequestBody Roles roles) throws Exception {
		rolesService.updateRole(roleId, roles);
		Response response = new Response();
		response.setMessage("Role updated successfully");
		response.setStatus(ErrorConstants.SUCCESS.toString());
		return ResponseEntity.ok(response);
	}
	
	@GetMapping
    public ResponseEntity<Response> getRoles(@SortDefault(sort = "name",direction = Sort.Direction.ASC)
                                             @PageableDefault(size = 10,page = 0)final Pageable pageable)throws Exception{
        Response response=rolesService.getRoles(pageable);
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Roles list");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<Response> getActiveRole() throws Exception{
        Response response=new Response();
        response.setMessage("Role list");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setResult(rolesService.getActiveRoles());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<Response> getRoleById(@PathVariable UUID roleId) throws Exception{
        Response response=new Response();
        response.setMessage("Role details");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setResult(rolesService.getRoleById(roleId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/module")
    public ResponseEntity<Response> getModule() throws Exception{
        Response response=new Response();
        response.setMessage("Role details");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setResult(rolesService.getModuleList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{roleId}")
    public ResponseEntity<Response> deleteRole(@PathVariable UUID roleId) throws Exception {
        rolesService.deleteRole(roleId);
        Response response = new Response();
        response.setMessage("Role deleted successfully");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
}
