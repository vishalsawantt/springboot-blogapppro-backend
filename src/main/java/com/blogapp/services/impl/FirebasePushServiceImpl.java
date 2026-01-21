package com.blogapp.services.impl;

import java.util.Map;
import org.springframework.stereotype.Service;
import com.blogapp.service.FirebasePushService;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;


@Service
public class FirebasePushServiceImpl implements FirebasePushService {

    @Override
    public void sendPush(String token, String title, String body, Map<String, String> data) {
        if (token == null || token.isBlank()) {
            return;
        }

        Message message = Message.builder()
                .setToken(token)
                .putAllData(data)
                .putData("title", title)
                .putData("description", body)
                .build();

        FirebaseMessaging.getInstance().sendAsync(message);
    }
}
