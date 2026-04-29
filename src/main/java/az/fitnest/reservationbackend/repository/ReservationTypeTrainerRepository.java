package az.fitnest.reservationbackend.repository;

import az.fitnest.reservationbackend.model.entity.ReservationTypeTrainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationTypeTrainerRepository extends JpaRepository<ReservationTypeTrainer, Long> {

    List<ReservationTypeTrainer> findByReservationTypeId(Long reservationTypeId);

    boolean existsByReservationTypeIdAndTrainerId(Long reservationTypeId, Long trainerId);

    @Modifying
    @Query("DELETE FROM ReservationTypeTrainer rtt WHERE rtt.reservationType.id = :typeId")
    void deleteByReservationTypeId(@Param("typeId") Long typeId);

    @Query("""
            SELECT DISTINCT rtt.trainerId
            FROM ReservationTypeTrainer rtt
            WHERE rtt.reservationType.gymId = :gymId
            """)
    List<Long> findDistinctTrainerIdsByGymId(@Param("gymId") Long gymId);
}