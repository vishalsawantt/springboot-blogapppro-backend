package com.blogapp.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.constants.Modules;
import com.blogapp.entity.RoleAction;
import com.blogapp.entity.Roles;
import com.blogapp.exception.BlogAppException;
import com.blogapp.repository.RoleActionRepository;
import com.blogapp.repository.RoleRepository;
import com.blogapp.service.RolesService;

@Service
public class RolesServiceImpl implements RolesService{
	
	@Autowired
	RoleRepository roleRepo;
	
	@Autowired
	RoleActionRepository roleActionRepo;

	@Override
	public void addRole(Roles roles) throws Exception {
		Roles exiRole = roleRepo.findByName(roles.getName());
		if(exiRole != null) {
			throw new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Role name already exists");
		}
		roleRepo.save(roles);
		roles.getActionList().forEach((action)->{
			action.setRole(roles);
			roleActionRepo.save(action);
		});
	}

	@Override
	public void updateRole(UUID roleId, Roles roles) throws Exception {
		Roles exiRole = getRoleById(roleId);
		if (!roles.getName().equalsIgnoreCase(exiRole.getName())){
            Roles exiRoles = roleRepo.findByName(roles.getName());
            if (exiRoles != null){
                throw  new BlogAppException(ErrorConstants.UNIQUE_KEY_EXISTS.toString(), "Role name already exists");
            }
        }
        Long count = roleRepo.userCount(exiRole.getName());
        exiRole.setName(roles.getName());
        exiRole.setDepartment(roles.getDepartment());
        exiRole.setDescription(roles.getDescription());
        if (!roles.isStatus() && count != 0L){
            throw new BlogAppException(ErrorConstants.INVALID.toString(), "You can't inactive this role");
        }else {
            exiRole.setStatus(roles.isStatus());
            roleRepo.save(exiRole);
        }
        roles.getActionList().forEach((action)->{
            if (null != action.getRoleActionId()){
                RoleAction exiAction=roleActionRepo.getById(action.getRoleActionId());
                exiAction.setModule(action.getModule());
                exiAction.setAddAction(action.isAddAction());
                exiAction.setUpdateAction(action.isUpdateAction());
                exiAction.setDeleteAction(action.isDeleteAction());
                exiAction.setListAction(action.isListAction());
                exiAction.setRole(exiRole);
                roleActionRepo.save(exiAction);
            }else {
                action.setRole(exiRole);
                roleActionRepo.save(action);
            }
        });
    }

	@Override
	public Roles getRoleById(UUID roleId) throws Exception {
		Roles role = roleRepo.findById(roleId)
				.orElseThrow(()-> new BlogAppException(ErrorConstants.NOT_FOUND.toString(), "Role not found"));
		role.setActionList(roleActionRepo.findAllByRoleOrderByModule(role));
		return role;
	}

	@Override
	public List<Roles> getActiveRoles() throws Exception {
		return roleRepo.findAllByStatus(true);
	}

	@Override
	public Response getRoles(Pageable pageable) throws Exception {
		Response response = new Response();
		Page<Roles> page = roleRepo.getRoles(pageable);
		response.setResult(page.getContent());
		response.setListCount(page.getTotalElements());
		return response;
	}

	@Override
	@Transactional
	public void deleteRole(UUID roleId) throws Exception {
		Roles role = getRoleById(roleId);
		Long userCount = roleRepo.userCount(role.getName());
		
		if (userCount > 0) {
			throw new BlogAppException(ErrorConstants.INVALID.toString(), "Cannot delete role. Users are associated with this role.");
		}
		
		roleActionRepo.deleteByRole(role);
		
		roleRepo.delete(role);
	}

	@Override
	public List<String> getModuleList() throws Exception {
		List<String> module = new ArrayList<>();
		for (Modules modules : Modules.values()) {
			module.add(modules.toString());
		}
		return module;
	}

}
