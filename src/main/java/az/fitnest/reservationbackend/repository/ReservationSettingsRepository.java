package az.fitnest.reservationbackend.repository;

import az.fitnest.reservationbackend.model.entity.ReservationSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReservationSettingsRepository extends JpaRepository<ReservationSettings, Long> {

    Optional<ReservationSettings> findByGymId(Long gymId);
}