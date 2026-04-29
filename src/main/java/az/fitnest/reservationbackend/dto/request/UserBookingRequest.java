package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserBookingRequest {

    @NotNull(message = "Slot məcburidir")
    private Long slotId;

    @Size(max = 500)
    private String note;
}