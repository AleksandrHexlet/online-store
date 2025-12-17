package ru.yandex.practicum.util;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class SessionManager {
    private static final String SESSION_ID_KEY = "sessionId";

    public String getOrCreateSessionId(HttpSession session) {
        String sessionId = (String) session.getAttribute(SESSION_ID_KEY);

        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            session.setAttribute(SESSION_ID_KEY, sessionId);
            log.debug("Created new sessionId: {}", sessionId);
        }

        return sessionId;
    }
}