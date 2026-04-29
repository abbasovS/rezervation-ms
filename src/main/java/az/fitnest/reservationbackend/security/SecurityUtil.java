package az.fitnest.reservationbackend.security;

import az.fitnest.reservationbackend.exception.ReservationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

    private SecurityUtil() {}


    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new ReservationException("UNAUTHORIZED",
                    "İstifadəçi tapılmadı", HttpStatus.UNAUTHORIZED);
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof Long id) {
            return id;
        }
        throw new ReservationException("UNAUTHORIZED",
                "İstifadəçi ID-si alına bilmədi", HttpStatus.UNAUTHORIZED);
    }
}