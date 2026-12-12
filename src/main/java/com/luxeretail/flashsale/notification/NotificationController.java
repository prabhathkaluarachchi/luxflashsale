package com.luxeretail.flashsale.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Profile("notification")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;

    @GetMapping
    public List<String> getNotifications() {
        return service.getNotificationLogs();
    }

    @PostMapping
    public String createNotification(@RequestBody Map<String, String> payload) {
        String message = payload.getOrDefault("message", "Order confirmation sent");
        service.getNotificationLogs().add(message);
        return "Notification logged: " + message;
    }
}