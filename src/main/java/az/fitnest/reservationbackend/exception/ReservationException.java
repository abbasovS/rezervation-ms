package az.fitnest.reservationbackend.exception;

import org.springframework.http.HttpStatus;

public class ReservationException extends RuntimeException {

    private final String errorCode;
    private final String messageAz;
    private final String messageEn;
    private final HttpStatus httpStatus;

    public ReservationException(String errorCode,
                                String messageAz,
                                HttpStatus httpStatus) {
        super(messageAz); // use messageAz as the default system message
        this.errorCode = errorCode;
        this.messageAz = messageAz;
        this.messageEn = messageAz;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessageAz() {
        return messageAz;
    }

    public String getMessageEn() {
        return messageEn;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}