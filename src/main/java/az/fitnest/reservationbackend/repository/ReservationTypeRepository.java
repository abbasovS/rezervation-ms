package az.fitnest.reservationbackend.repository;

import az.fitnest.reservationbackend.model.entity.ReservationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationTypeRepository extends JpaRepository<ReservationType, Long> {

    List<ReservationType> findByGymId(Long gymId);

    Optional<ReservationType> findByIdAndGymId(Long id, Long gymId);

    boolean existsByGymIdAndNameIgnoreCase(Long gymId, String name);

    @Query("""
            SELECT COUNT(s) > 0
            FROM ReservationSlot s
            WHERE s.reservationType.id = :typeId
              AND s.status <> az.fitnest.reservationbackend.model.enums.SlotStatus.CANCELLED
            """)
    boolean hasActiveSlots(@Param("typeId") Long typeId);
}