package az.fitnest.reservationbackend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ReservationTypeTrainersRequest {

    @NotEmpty(message = "Ən azı bir məşqçi seçilməlidir")
    private List<@NotNull Long> trainerIds;
}