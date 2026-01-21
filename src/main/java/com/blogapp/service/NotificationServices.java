package com.blogapp.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

import com.blogapp.bo.Response;
import com.blogapp.entity.Notification;

public interface NotificationServices {

	void addNotification(Notification notification);

	void updateNotification(UUID notificationId, Notification notification) throws Exception;

	Response getNotifications(String searchBy, Pageable pageable) throws Exception;

	Notification getNotificationById(UUID notificationId) throws Exception;

	void addAll(List<Notification> notificationList);
}
