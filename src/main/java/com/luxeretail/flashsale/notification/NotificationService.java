package com.luxeretail.flashsale.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
public class NotificationService {
    private final List<String> logs = new CopyOnWriteArrayList<>();

    public void sendOrderConfirmation(String email, Long orderId, String sku) {
        String message = "[" + LocalDateTime.now() + "] Order #" + orderId + " (" + sku + ") confirmed -> Sent to " + email;
        logs.add(message);
        log.info("NOTIFICATION DISPATCHED: {}", message);
    }

    public List<String> getNotificationLogs() {
        return logs;
    }
}
