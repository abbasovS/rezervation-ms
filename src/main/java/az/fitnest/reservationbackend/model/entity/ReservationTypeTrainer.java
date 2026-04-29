package az.fitnest.reservationbackend.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "reservation_type_trainers",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_type_trainer",
                columnNames = {"reservation_type_id", "trainer_id"}
        )
)
@Getter
@Setter
public class ReservationTypeTrainer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_type_id", nullable = false)
    private ReservationType reservationType;

    @Column(name = "trainer_id", nullable = false)
    private Long trainerId;
}