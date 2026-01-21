package com.blogapp.service;

import com.blogapp.dto.EmailData;

public interface KafkaClientProducerService {
	
	void sendSMS(String mobile, String smsType, String data1, String data2) throws Exception;
	
	void sendMail(EmailData emailData) throws Exception;
	 
	void sendNotification(String deviceId, String smsType, String data1, String data2) throws Exception;
}
