package az.fitnest.reservationbackend.dto.request;

import az.fitnest.reservationbackend.model.enums.SlotStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SlotStatusRequest {

    @NotNull(message = "Status məcburidir")
    private SlotStatus status;

    @Size(max = 500)
    private String reason;
}