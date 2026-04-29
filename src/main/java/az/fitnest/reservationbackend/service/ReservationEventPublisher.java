package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.dto.event.ReservationLifecycleEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationEventPublisher {

    private final org.springframework.beans.factory.ObjectProvider<KafkaTemplate<String, Object>> kafkaTemplateProvider;

    @Value("${reservation.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Value("${reservation.kafka.topic.lifecycle:reservation-lifecycle-events}")
    private String lifecycleTopic;

    public void publishLifecycle(ReservationLifecycleEvent event) {
        if (!kafkaEnabled) {
            return;
        }
        KafkaTemplate<String, Object> template = kafkaTemplateProvider.getIfAvailable();
        if (template == null) {
            log.warn("Kafka enabled but KafkaTemplate is unavailable, event skipped: {}", event.getEventId());
            return;
        }
        template.send(lifecycleTopic, String.valueOf(event.getGymId()), event);
    }
}
