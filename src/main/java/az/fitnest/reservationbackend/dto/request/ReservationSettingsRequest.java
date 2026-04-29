package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ReservationSettingsRequest {

    private boolean bookingRequired = true;

    @NotBlank(message = "Approval mode məcburidir")
    @Pattern(regexp = "MANUAL|AUTO", message = "approvalMode yalnız MANUAL və ya AUTO ola bilər")
    private String approvalMode;

    @Min(value = 0, message = "Ləğv pəncərəsi mənfi ola bilməz")
    private int cancellationWindowMinutes;

    @Min(value = 0, message = "Auto bağlama vaxtı mənfi ola bilməz")
    private int autoCloseBeforeMinutes;
}