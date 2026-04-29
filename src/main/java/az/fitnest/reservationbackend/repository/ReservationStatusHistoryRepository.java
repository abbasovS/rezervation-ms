package az.fitnest.reservationbackend.repository;

import az.fitnest.reservationbackend.model.entity.ReservationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationStatusHistoryRepository extends JpaRepository<ReservationStatusHistory, Long> {

    List<ReservationStatusHistory> findAllByBookingIdOrderByCreatedAtDesc(Long bookingId);
}