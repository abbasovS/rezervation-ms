package az.fitnest.reservationbackend.dto.response;

import lombok.Data;

import java.time.Instant;

@Data
public class ReservationBookingResponse {
    private Long id;
    private Long userId;
    private Long slotId;
    private String bookingSource;
    private String status;
    private String note;
    private Instant createdAt;
}