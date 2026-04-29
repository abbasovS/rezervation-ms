package az.fitnest.reservationbackend.repository;

import az.fitnest.reservationbackend.model.entity.ReservationSlot;
import az.fitnest.reservationbackend.model.enums.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationSlotRepository extends JpaRepository<ReservationSlot, Long> {

    // JOIN FETCH ilə — reservationType lazy proxy problemini həll edir
    @Query("""
            SELECT s FROM ReservationSlot s
            JOIN FETCH s.reservationType
            WHERE s.gymId = :gymId
              AND s.slotDate = :slotDate
            """)
    List<ReservationSlot> findAllByGymIdAndSlotDateWithType(
            @Param("gymId") Long gymId,
            @Param("slotDate") LocalDate slotDate);

    List<ReservationSlot> findAllByGymIdAndSlotDate(Long gymId, LocalDate slotDate);

    List<ReservationSlot> findAllByGymIdAndSlotDateBetween(Long gymId, LocalDate from, LocalDate to);

    @Query("""
            SELECT COUNT(s) > 0 FROM ReservationSlot s
            WHERE s.gymId = :gymId
              AND s.trainerId = :trainerId
              AND s.slotDate = :slotDate
              AND s.status != 'CANCELLED'
              AND s.startTime < :endTime
              AND s.endTime > :startTime
              AND (:excludeSlotId IS NULL OR s.id != :excludeSlotId)
            """)
    boolean existsOverlappingSlot(@Param("gymId") Long gymId,
                                  @Param("trainerId") Long trainerId,
                                  @Param("slotDate") LocalDate slotDate,
                                  @Param("startTime") LocalTime startTime,
                                  @Param("endTime") LocalTime endTime,
                                  @Param("excludeSlotId") Long excludeSlotId);

    @Query("""
            SELECT s.slotDate, COUNT(s) FROM ReservationSlot s
            WHERE s.gymId = :gymId
              AND YEAR(s.slotDate) = :year
              AND MONTH(s.slotDate) = :month
            GROUP BY s.slotDate
            """)
    List<Object[]> countSlotsByDateForMonth(@Param("gymId") Long gymId,
                                            @Param("year") int year,
                                            @Param("month") int month);

    boolean existsByReservationTypeIdAndStatusNot(Long reservationTypeId, SlotStatus status);
}