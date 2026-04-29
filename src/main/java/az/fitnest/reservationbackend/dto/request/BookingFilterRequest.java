package az.fitnest.reservationbackend.dto.request;

import az.fitnest.reservationbackend.model.enums.BookingStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingFilterRequest {

    private BookingStatus status;
    private String search;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Long trainerId;
    private Long slotId;
    private int page = 0;
    private int size = 20;
}