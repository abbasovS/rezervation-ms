package az.fitnest.reservationbackend.dto.response;

import az.fitnest.reservationbackend.model.enums.SlotStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ReservationSlotResponse {
    private Long id;
    private Long gymId;
    private Long reservationTypeId;
    private String reservationTypeName;
    private TrainerSummary trainer;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
    private int occupiedCapacity;
    private SlotStatus status;
    private String note;


    public String getCapacityDisplay() {
        return occupiedCapacity + " / " + maxCapacity;
    }
}