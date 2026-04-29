package az.fitnest.reservationbackend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserSummary {
    private Long id;
    private String fullName;
    private String phone;
    private String avatarUrl;
}