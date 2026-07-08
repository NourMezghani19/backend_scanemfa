package com.loyalty.backend.service;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionService {
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    public void put(String token, String identite) {
        sessions.put(token, identite);
    }

    public String get(String token) {
        return sessions.get(token);
    }

    public void remove(String token) {
        sessions.remove(token);
    }
}