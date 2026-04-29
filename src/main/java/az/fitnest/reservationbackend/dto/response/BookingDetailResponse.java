package az.fitnest.reservationbackend.dto.response;

import az.fitnest.reservationbackend.model.enums.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class BookingDetailResponse {
    private Long id;
    private UserSummary user;
    private ReservationSlotResponse slot;
    private BookingStatus status;
    private String bookingSource;
    private String note;
    private String cancellationReason;
    private LocalDateTime createdAt;
    private List<StatusHistoryResponse> statusHistory;
}