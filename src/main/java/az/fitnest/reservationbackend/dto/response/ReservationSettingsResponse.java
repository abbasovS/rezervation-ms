package az.fitnest.reservationbackend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReservationSettingsResponse {
    private Long gymId;
    private boolean bookingRequired;
    private String approvalMode;
    private int cancellationWindowMinutes;
    private int autoCloseBeforeMinutes;
}