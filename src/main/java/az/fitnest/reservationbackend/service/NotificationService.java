package az.fitnest.reservationbackend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final org.springframework.beans.factory.ObjectProvider<KafkaTemplate<String, Object>> kafkaTemplateProvider;

    @Value("${reservation.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Value("${reservation.kafka.topic.notifications:notification-events}")
    private String notificationTopic;

    public void notifyBookingStatus(Long userId, String status, String message) {
        if (!kafkaEnabled) {
            return;
        }
        KafkaTemplate<String, Object> template = kafkaTemplateProvider.getIfAvailable();
        if (template == null) {
            log.warn("Kafka enabled but KafkaTemplate is unavailable, notification skipped for user={}", userId);
            return;
        }
        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "timestamp", System.currentTimeMillis(),
                "type", "PUSH",
                "recipient", String.valueOf(userId),
                "subject", "Rezervasiya yeniləndi",
                "body", message,
                "templateName", "",
                "variables", Map.of("userId", String.valueOf(userId), "status", status)
        );
        template.send(notificationTopic, String.valueOf(userId), event);
    }
}
