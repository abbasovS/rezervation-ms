package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class CancellationReasonRequiredException extends ReservationException {

    public CancellationReasonRequiredException() {
        super(
                "CANCELLATION_REASON_REQUIRED",
                "Ləğv səbəbi göndərilməyib",
                HttpStatus.UNPROCESSABLE_ENTITY
        );
    }
}