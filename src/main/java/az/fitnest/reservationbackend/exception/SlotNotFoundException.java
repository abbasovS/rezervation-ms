package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class SlotNotFoundException extends ReservationException {

    public SlotNotFoundException(Long id) {
        super(
                "SLOT_NOT_FOUND",
                "Slot tapılmadı: " + id,
                HttpStatus.NOT_FOUND
        );
    }
}