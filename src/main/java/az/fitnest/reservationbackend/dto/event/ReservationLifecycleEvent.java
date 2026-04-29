package az.fitnest.reservationbackend.dto.event;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReservationLifecycleEvent {
    private String eventId;
    private Long timestamp;
    private String source;
    private String action;
    private Long gymId;
    private Long slotId;
    private Long bookingId;
    private Long userId;
    private String status;
    private String reason;
    private Long changedBy;
}
