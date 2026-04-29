package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class ReservationTypeRequiredException extends ReservationException {

    public ReservationTypeRequiredException() {
        super(
                "RESERVATION_TYPE_REQUIRED",
                "Rezervasiya növü seçilməyib",
                HttpStatus.BAD_REQUEST
        );
    }
}