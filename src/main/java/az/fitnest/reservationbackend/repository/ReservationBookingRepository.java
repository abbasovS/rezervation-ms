package az.fitnest.reservationbackend.repository;

import az.fitnest.reservationbackend.model.entity.ReservationBooking;
import az.fitnest.reservationbackend.model.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationBookingRepository extends JpaRepository<ReservationBooking, Long> {


    boolean existsBySlotIdAndUserIdAndStatusIn(Long slotId, Long userId, List<BookingStatus> statuses);


    @Query("""
            SELECT b FROM ReservationBooking b
            JOIN b.slot s
            WHERE s.gymId = :gymId
              AND (:status IS NULL OR b.status = :status)
              AND (:userId IS NULL OR b.userId = :userId)
              AND (:slotId IS NULL OR s.id = :slotId)
              AND (:trainerId IS NULL OR s.trainerId = :trainerId)
              AND (:dateFrom IS NULL OR s.slotDate >= :dateFrom)
              AND (:dateTo IS NULL OR s.slotDate <= :dateTo)
            ORDER BY b.createdAt DESC
            """)
    Page<ReservationBooking> findAllByFilter(@Param("gymId") Long gymId,
                                             @Param("status") BookingStatus status,
                                             @Param("userId") Long userId,
                                             @Param("slotId") Long slotId,
                                             @Param("trainerId") Long trainerId,
                                             @Param("dateFrom") LocalDate dateFrom,
                                             @Param("dateTo") LocalDate dateTo,
                                             Pageable pageable);


	@Query("""
			SELECT b.status, COUNT(b) FROM ReservationBooking b
			JOIN b.slot s
			WHERE s.gymId = :gymId
			  AND (:year IS NULL OR EXTRACT(YEAR FROM s.slotDate) = :year)
			  AND (:month IS NULL OR EXTRACT(MONTH FROM s.slotDate) = :month)
			GROUP BY b.status
			""")
	List<Object[]> countByStatusForGym(@Param("gymId") Long gymId,
	                                   @Param("year") Integer year,
	                                   @Param("month") Integer month);


    List<ReservationBooking> findAllBySlotIdAndStatusIn(Long slotId, List<BookingStatus> statuses);
}