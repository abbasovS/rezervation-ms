package az.fitnest.reservationbackend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookingStatsResponse {
    private long totalBookings;
    private long pendingCount;
    private long confirmedCount;
    private long cancelledCount;
    private long rejectedCount;
    private long completedCount;
    private long noShowCount;
}