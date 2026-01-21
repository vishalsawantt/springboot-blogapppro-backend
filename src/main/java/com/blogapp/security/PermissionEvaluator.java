package com.blogapp.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.blogapp.constants.Modules;
import com.blogapp.constants.RoleActions;
import com.blogapp.entity.RoleAction;
import com.blogapp.entity.Users;
import com.blogapp.repository.RoleActionRepository;
import com.blogapp.service.UsersService;
import java.util.List;
import java.util.Optional;

@Component(value = "permissionEvaluator")
public class PermissionEvaluator {

    @Autowired
    private UsersService userService;

    @Autowired
    private RoleActionRepository roleActionRepo;

    public PermissionEvaluator(UsersService userService) {
        this.userService = userService;
    }

    public boolean checkPermission(String moduleStr, String actionStr) throws Exception{
        Modules module = Modules.valueOf(moduleStr);
        RoleActions action = RoleActions.valueOf(actionStr);
        boolean hasPermission = false;
        Users user = userService.getLoggedInUser();
        List<RoleAction> actionList = roleActionRepo.findAllByRole(user.getRole());

        Optional<RoleAction> exiAction = actionList.stream()
                .filter(p->p.getModule().equals(module))
                .findFirst();

        if(exiAction.isPresent() && ((action.equals(RoleActions.ADD) && exiAction.get().isAddAction())
                || (action.equals(RoleActions.UPDATE) && exiAction.get().isUpdateAction())
                || (action.equals(RoleActions.LIST) && exiAction.get().isListAction())
                || (action.equals(RoleActions.DELETE) && exiAction.get().isDeleteAction()))) {
            hasPermission = true;
        }
        return hasPermission;
    }
}

