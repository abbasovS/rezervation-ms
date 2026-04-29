package az.fitnest.reservationbackend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrainerSummary {
    private Long id;
    private String fullName;
}