package com.blogapp.controller;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.entity.Notification;
import com.blogapp.service.NotificationServices;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${url.prefix}/notification")
public class NotificationController {
	
	@Autowired
	private NotificationServices notificationServices;
	
	/*Add notification*/
	@PreAuthorize("@permissionEvaluator.checkPermission('NOTIFICATION', 'ADD')")
	@PostMapping
	public ResponseEntity<Response> addNotification(@Valid @RequestBody Notification notification) throws Exception {
		notificationServices.addNotification(notification);
		Response response = new Response();
		response.setMessage("Notification added");
		response.setStatus(ErrorConstants.SUCCESS.toString());
		return ResponseEntity.ok(response);
	}
	
	 /*Update notification*/
    @PreAuthorize("@permissionEvaluator.checkPermission('NOTIFICATION', 'UPDATE')")
    @PutMapping("/{notificationId}")
    public ResponseEntity<Response> updateNotification(@PathVariable UUID notificationId, @Valid @RequestBody Notification notification) throws Exception{
        notificationServices.updateNotification(notificationId,notification);
        Response response = new Response();
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Notification updated successfully.");
        return ResponseEntity.ok(response);
    }

    /*List notification*/
    //@PreAuthorize("@permissionEvaluator.checkPermission('NOTIFICATION', 'LIST')")
    @GetMapping("/list")
    public ResponseEntity<Response> listNotification(
            @RequestParam(name = "searchBy", required = false) String searchBy,
            @PageableDefault(size = 10, page = 0) final Pageable pageable) throws Exception {
        Response response = notificationServices.getNotifications(searchBy, pageable);
        response.setStatus(ErrorConstants.SUCCESS.toString());
        response.setMessage("Notification list retrieved successfully");
        return ResponseEntity.ok(response);
    }
}
