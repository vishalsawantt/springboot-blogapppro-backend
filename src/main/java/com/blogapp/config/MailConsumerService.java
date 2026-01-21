package com.blogapp.config;

import com.blogapp.dto.EmailData;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MailConsumerService {

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${email.from}")
    private String from;

    public MailConsumerService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @KafkaListener(topics = "${kafka.topic.mail}", groupId = "blogapp-mail-consumer")
    public void consumeMailMessage(String message) {
        try {
            log.info("Received mail message from Kafka: {}", message);
            EmailData emailData = objectMapper.readValue(message, EmailData.class);
            if ("USER_REGISTRATION_SUCCESS".equalsIgnoreCase(emailData.getEmailType())) {
                sendRegistrationEmail(emailData);
            } else if ("FORGOT_PASSWORD_OTP".equalsIgnoreCase(emailData.getEmailType())) {
            	sendForgotPasswordOtpEmail(emailData);
            } else {
                log.warn("Unknown emailType: {}", emailData.getEmailType());
            }
        } catch (Exception e) {
            log.error("Error while processing mail message", e);
        }
    }

    private void sendRegistrationEmail(EmailData emailData)  {
    	try {
        String subject = "Welcome to BlogApp-Pro – Your Account is Ready";
        // Simple HTML template
        String body = """
                <html>
                  <body style="font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 0; margin: 0;">
                    <table width="100%%" cellpadding="0" cellspacing="0" style="padding: 20px 0;">
                      <tr>
                        <td align="center">
                          <table width="600" cellpadding="0" cellspacing="0" 
                                 style="background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.08);">
                            <tr>
                              <td style="background-color: #4a6cf7; padding: 16px 24px;">
                                <h2 style="color: #ffffff; margin: 0; font-size: 20px;">
                                  BlogApp-Pro
                                </h2>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding: 24px;">
                                <h3 style="margin-top: 0; color: #333333;">
                                  Welcome, %s!
                                </h3>
                                <p style="color: #555555; line-height: 1.6;">
                                  Thank you for creating your account with <strong>BlogApp-Pro</strong>.
                                </p>
                                <p style="color: #555555; line-height: 1.6;">
                                  Your registration was successful. You can now log in, create blog posts, 
                                  read content, and interact with the community.
                                </p>
                                <p style="color: #555555; line-height: 1.6;">
                                  If you did not request this account, please ignore this email or contact our support team.
                                </p>
                                <p style="margin-top: 24px;">
                                  <a href="#" 
                                     style="background-color: #4a6cf7; color: #ffffff; text-decoration: none; padding: 10px 20px; border-radius: 4px; font-size: 14px;">
                                    Go to BlogApp-Pro
                                  </a>
                                </p>
                                <p style="color: #999999; font-size: 12px; margin-top: 24px;">
                                  This is an automated message. Please do not reply directly to this email.
                                </p>
                              </td>
                            </tr>
                            <tr>
                              <td style="background-color: #f0f0f0; padding: 12px 24px; text-align: center;">
                                <span style="color: #999999; font-size: 12px;">
                                  &copy; %s BlogApp-Pro. All rights reserved.
                                </span>
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </body>
                </html>
                """.formatted(emailData.getToName(), String.valueOf(java.time.Year.now().getValue()));

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, "UTF-8");

        helper.setFrom(from);
        helper.setTo(emailData.getEmail());
        helper.setSubject(subject);
        helper.setText(body, true); // true = HTML

        mailSender.send(mimeMessage);

        log.info("Registration HTML email sent to {}", emailData.getEmail());
    } catch (Exception e) {
    	log.error(
    			"OTP mail failed for email={} but Kafka offset committed",
                emailData.getEmail(),
                e);
    	}
    }
    
    private void sendForgotPasswordOtpEmail(EmailData emailData) {
    	try {

        String subject = "BlogApp - Password Reset OTP";

        String body = """
            <html>
              <body style="font-family: Arial;">
                <h3>Hello %s,</h3>
                <p>You requested to reset your password.</p>
                <p><b>Your OTP is: %d</b></p>
                <p>This OTP is valid for 15 minutes.</p>
                <p>If you did not request this, please ignore this email.</p>
                <br/>
                <small>— BlogApp Team</small>
              </body>
            </html>
            """.formatted(
                emailData.getToName(),
                emailData.getOtp()
            );

        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");

        helper.setFrom(from);
        helper.setTo(emailData.getEmail());
        helper.setSubject(subject);
        helper.setText(body, true);

        mailSender.send(msg);
    }catch (Exception e) {
    	log.error(
    			"OTP mail failed for email={} but Kafka offset committed",
                emailData.getEmail(),
                e);
    	}
    }

}

