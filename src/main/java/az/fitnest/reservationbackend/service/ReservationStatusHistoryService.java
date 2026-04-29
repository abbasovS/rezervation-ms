package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.model.entity.ReservationBooking;
import az.fitnest.reservationbackend.model.entity.ReservationStatusHistory;
import az.fitnest.reservationbackend.model.enums.BookingStatus;
import az.fitnest.reservationbackend.repository.ReservationStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationStatusHistoryService {

    private final ReservationStatusHistoryRepository historyRepository;

    public void record(ReservationBooking booking,
                       BookingStatus oldStatus,
                       BookingStatus newStatus,
                       Long changedBy,
                       String reason) {
        ReservationStatusHistory history = new ReservationStatusHistory();
        history.setBooking(booking);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setReason(reason);
        historyRepository.save(history);
    }

    public List<ReservationStatusHistory> getHistory(Long bookingId) {return historyRepository.findAllByBookingIdOrderByCreatedAtDesc(bookingId);
    }
}