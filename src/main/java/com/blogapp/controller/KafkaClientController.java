package com.blogapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blogapp.bo.Response;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.dto.EmailData;
import com.blogapp.service.KafkaClientProducerService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("${url.prefix}/kafka-client")
public class KafkaClientController {

    @Autowired
    private KafkaClientProducerService kafkaClientProducerService;

    @PostMapping("/send-mail")
    public ResponseEntity<Response> sendMail(@RequestBody EmailData emailData) throws Exception {
        kafkaClientProducerService.sendMail(emailData);
        Response response = new Response();
        response.setMessage("Mail sent from client");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        log.info("sending email data "+emailData);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-sms")
    public ResponseEntity<Response> sendSMS(@RequestParam String mobile,@RequestParam String smsType,@RequestParam String data1,@RequestParam String data2) throws Exception {
        kafkaClientProducerService.sendSMS(mobile, smsType, data1, data2);
        Response response = new Response();
        response.setMessage("SMS sent from client");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/send-notification")
    public ResponseEntity<Response> sendNotification(@RequestParam String deviceId,@RequestParam String smsType,@RequestParam String data1,@RequestParam String data2) throws Exception {
        kafkaClientProducerService.sendNotification(deviceId, smsType, data1, data2);
        Response response = new Response();
        response.setMessage("Notification sent from client");
        response.setStatus(ErrorConstants.SUCCESS.toString());
        return ResponseEntity.ok(response);
    }
    
}
