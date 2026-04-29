package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BookingCancelRequest {

    @NotBlank(message = "Ləğv səbəbi məcburidir")
    @Size(max = 500, message = "Səbəb 500 simvoldan çox ola bilməz")
    private String cancelReason;
}