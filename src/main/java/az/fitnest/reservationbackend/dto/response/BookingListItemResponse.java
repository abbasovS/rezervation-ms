package az.fitnest.reservationbackend.dto.response;

import az.fitnest.reservationbackend.model.enums.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class BookingListItemResponse {
    private Long id;
    private String userFullName;
    private String userPhone;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String reservationTypeName;
    private String trainerFullName;
    private BookingStatus status;
    private String bookingSource;
    private LocalDateTime createdAt;
}