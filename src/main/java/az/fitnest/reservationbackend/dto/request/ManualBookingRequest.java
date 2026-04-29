package az.fitnest.reservationbackend.dto.request;

import az.fitnest.reservationbackend.model.enums.BookingStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

// ─── Admin manual rezervasiya ──────────────────────────────────────────────

@Data
public class ManualBookingRequest {

    @NotNull(message = "Slot məcburidir")
    private Long slotId;

    @NotNull(message = "İstifadəçi məcburidir")
    private Long userId;

    @Size(max = 500)
    private String note;


    private BookingStatus status = BookingStatus.CONFIRMED;
}