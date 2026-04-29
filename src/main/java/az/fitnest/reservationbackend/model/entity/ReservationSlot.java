package az.fitnest.reservationbackend.model.entity;

import az.fitnest.reservationbackend.model.enums.SlotStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservation_slots")
@Getter
@Setter
public class ReservationSlot extends BaseEntity {

    @Column(name = "gym_id", nullable = false)
    private Long gymId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_type_id", nullable = false)
    private ReservationType reservationType;

    @Column(name = "trainer_id", nullable = false)
    private Long trainerId;

    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "max_capacity", nullable = false)
    private Integer maxCapacity;

    @Column(name = "occupied_capacity", nullable = false)
    private Integer occupiedCapacity = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SlotStatus status = SlotStatus.OPEN;

    @Column(name = "note")
    private String note;
}