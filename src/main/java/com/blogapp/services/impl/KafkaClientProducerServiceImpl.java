package com.blogapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.blogapp.constants.KafkaConstants;
import com.blogapp.dto.EmailData;
import com.blogapp.service.KafkaClientProducerService;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class KafkaClientProducerServiceImpl implements KafkaClientProducerService{

	@Value("${kafka.topic.sms}")
	private String kafkaSmsTopic;
	
	@Value("${kafka.topic.mail}")
	private String KafkaEmailTopic;
	
	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;
	
	@Override
	public void sendSMS(String mobile, String smsType, String data1, String data2) throws Exception {
		String payload = mobile+","+smsType+","+data1+","+data2;
		log.info("payload id "+payload);
		kafkaTemplate.send(kafkaSmsTopic, payload);
	}

	@Override
	public void sendMail(EmailData emailData) throws Exception {
		ObjectMapper objectMapper = new ObjectMapper();
		String jsonData = objectMapper.writeValueAsString(emailData);
		kafkaTemplate.send(KafkaEmailTopic, jsonData);
	}

	@Override
	public void sendNotification(String deviceId, String smsType, String data1, String data2) throws Exception {
		String payload = deviceId+","+smsType+","+data1+","+data2;
		log.info("payload is "+payload);
		kafkaTemplate.send(KafkaConstants.TOPIC_NOTIFICATION,payload);
	}

}
