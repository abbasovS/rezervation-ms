package az.fitnest.reservationbackend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuditLogService {

    public void log(String action, Long gymId, Long entityId) {
        log.info("[AUDIT] action={} gymId={} entityId={}", action, gymId, entityId);
    }

    public void log(String action, Long gymId, Long entityId, Long changedBy) {
        log.info("[AUDIT] action={} gymId={} entityId={} changedBy={}", action, gymId, entityId, changedBy);
    }

    public void logBookingStatus(Long bookingId, String oldStatus, String newStatus, Long changedBy, String reason) {
        log.info("[AUDIT] bookingId={} {} -> {} changedBy={} reason={}",
                bookingId, oldStatus, newStatus, changedBy, reason);
    }
}