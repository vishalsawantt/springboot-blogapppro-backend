package com.blogapp.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.entity.Notification;
import com.blogapp.entity.Users;
import com.blogapp.exception.BlogAppException;
import com.blogapp.repository.NotificationRepository;
import com.blogapp.service.NotificationServices;
import com.blogapp.service.UsersService;

@Service
public class NotificationServicesImpl implements NotificationServices{
	
	@Autowired
	private NotificationRepository notificationRepository;
	
	@Autowired
	private UsersService usersService;

	@Override
	public void addNotification(Notification notification) {
		notificationRepository.save(notification);
	}

	@Override
	public void updateNotification(UUID notificationId, Notification notification) throws Exception {
		Notification exiNotification = getNotificationById(notificationId);
		exiNotification.setNotificationType(notification.getNotificationType());
		exiNotification.setRead(notification.isRead());
		exiNotification.setTitle(notification.getTitle());
		exiNotification.setDescription(notification.getDescription());
		exiNotification.setImage(notification.getImage());
		notificationRepository.save(exiNotification);
	}

	@Override
	public Response getNotifications(String searchBy, Pageable pageable) throws Exception {
		Users users = usersService.getLoggedInUser();
		Response response = new Response();
		Page<Notification> page = notificationRepository.getUserNotifications(
				searchBy != null ? searchBy.trim() : null, users, pageable);
		response.setResult(page.getContent());
		response.setListCount(page.getTotalElements());
		response.setStatus(ErrorConstants.SUCCESS.toString());
		return response;
	}

	@Override
	public Notification getNotificationById(UUID notificationId) throws Exception {
		return notificationRepository.findById(notificationId).orElseThrow(()->new BlogAppException(ErrorConstants.NOT_FOUND.toString(), "Notification not found"));
	}

	@Async
	@Override
	public void addAll(List<Notification> notificationList) {
		notificationRepository.saveAll(notificationList);
		
	}
}
