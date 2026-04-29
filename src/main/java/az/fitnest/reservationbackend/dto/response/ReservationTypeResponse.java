package az.fitnest.reservationbackend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ReservationTypeResponse {
    private Long id;
    private String name;
    private boolean isActive;
    private List<TrainerSummary> trainers;
    private LocalDateTime createdAt;
}