package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class CapacityFullException extends ReservationException {

    public CapacityFullException() {
        super(
                "CAPACITY_FULL",
                "Slot doludur",
                HttpStatus.CONFLICT
        );
    }
}