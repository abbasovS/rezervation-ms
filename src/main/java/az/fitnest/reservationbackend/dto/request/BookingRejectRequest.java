package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BookingRejectRequest {

    @Size(max = 500, message = "Səbəb 500 simvoldan çox ola bilməz")
    private String reason;
}