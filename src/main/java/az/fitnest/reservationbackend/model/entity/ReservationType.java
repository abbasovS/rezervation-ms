package az.fitnest.reservationbackend.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "reservation_types")
@Getter
@Setter
public class ReservationType extends BaseEntity {

    @Column(name = "gym_id", nullable = false)
    private Long gymId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}