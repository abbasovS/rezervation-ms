package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalTime;

@Data
public class ReservationSlotUpdateRequest {

    private Long trainerId;

    private LocalTime startTime;

    private LocalTime endTime;

    @Min(1)
    @Max(99)
    private Integer maxCapacity;

    private String note;
}