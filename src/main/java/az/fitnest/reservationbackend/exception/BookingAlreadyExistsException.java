package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class BookingAlreadyExistsException extends ReservationException {

    public BookingAlreadyExistsException() {
        super(
                "BOOKING_ALREADY_EXISTS",
                "İstifadəçi artıq rezervasiya edib",
                HttpStatus.CONFLICT
        );
    }
}