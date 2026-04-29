package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;



@Data
public class ReservationTypeRequest {

    @NotBlank(message = "Ad boş ola bilməz")
    @Size(min = 3, max = 50, message = "Ad 3-50 simvol arasında olmalıdır")
    private String name;

    private boolean isActive = true;
}