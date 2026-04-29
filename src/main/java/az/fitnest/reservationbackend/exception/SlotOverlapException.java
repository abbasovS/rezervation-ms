package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class SlotOverlapException extends ReservationException {

    public SlotOverlapException() {
        super(
                "SLOT_OVERLAP",
                "Məşqçi üçün üst-üstə düşən slot var",
                HttpStatus.CONFLICT
        );
    }
}