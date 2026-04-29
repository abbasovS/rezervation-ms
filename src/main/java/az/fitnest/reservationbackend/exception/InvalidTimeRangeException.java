package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class InvalidTimeRangeException extends ReservationException {

    public InvalidTimeRangeException() {
        super(
                "INVALID_TIME_RANGE",
                "Başlama vaxtı bitmə vaxtından böyük ola bilməz",
                HttpStatus.BAD_REQUEST
        );
    }
}