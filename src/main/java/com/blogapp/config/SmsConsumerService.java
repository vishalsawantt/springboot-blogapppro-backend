package com.blogapp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.blogapp.constants.SMSTYPE;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SmsConsumerService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${sms.api.url}")
    private String apiUrl;

    @Value("${sms.api.key}")
    private String apiKey;

    @Value("${sms.template.id}")
    private String templateName;

    @KafkaListener(topics = "${kafka.topic.sms}", groupId = "blogapp-sms-consumer")
    public void consumeSmsMessage(String message) {
        try {
            String[] parts = message.split(",", -1);

            String mobile = parts[0];
            String smsType = parts[1];
            String otp = parts.length > 2 ? parts[2] : "";

            if (SMSTYPE.FORGOT_PASSWORD_OTP.toString().equalsIgnoreCase(smsType)) {
                sendOtpSms(mobile, otp);
            }

        } catch (Exception e) {
            log.error("Error processing SMS message", e);
        }
    }

    private void sendOtpSms(String mobile, String otp) {
        try {
            // Convert to international format
            String phone = "91" + mobile;

            String url = apiUrl + apiKey +
                    "/SMS/" + phone +
                    "/" + otp +
                    "/" + templateName;

            log.info("Calling 2Factor API: {}", url);

            ResponseEntity<String> response =
                    restTemplate.getForEntity(url, String.class);

            log.info("2Factor response: {}", response.getBody());

        } catch (Exception e) {
            log.error("Failed to send OTP SMS", e);
        }
    }
}
