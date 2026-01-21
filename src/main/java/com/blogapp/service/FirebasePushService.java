package com.blogapp.service;

import java.util.Map;

public interface FirebasePushService {
    void sendPush(String token, String title, String body, Map<String, String> data);
}
