package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class BookingNotFoundException extends ReservationException {

    public BookingNotFoundException(Long id) {
        super(
                "BOOKING_NOT_FOUND",
                "Rezervasiya tapılmadı: " + id,
                HttpStatus.NOT_FOUND
        );
    }
}