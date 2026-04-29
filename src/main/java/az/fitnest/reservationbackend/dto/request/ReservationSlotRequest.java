package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationSlotRequest {

    @NotNull(message = "Rezervasiya növü məcburidir")
    private Long reservationTypeId;

    @NotNull(message = "Məşqçi məcburidir")
    private Long trainerId;

    @NotNull(message = "Tarix məcburidir")
    @FutureOrPresent(message = "Tarix keçmiş ola bilməz")
    private LocalDate slotDate;

    @NotNull(message = "Başlama vaxtı məcburidir")
    private LocalTime startTime;

    @NotNull(message = "Bitmə vaxtı məcburidir")
    private LocalTime endTime;

    @NotNull
    @Min(value = 1, message = "Minimum 1 yer olmalıdır")
    @Max(value = 99, message = "Maksimum 99 yer ola bilər")
    private Integer maxCapacity;

    @Size(max = 500)
    private String note;
}



