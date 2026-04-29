package az.fitnest.reservationbackend.model.entity;

import az.fitnest.reservationbackend.model.enums.BookingStatus;
import az.fitnest.reservationbackend.model.entity.BaseEntity;
import az.fitnest.reservationbackend.model.entity.ReservationBooking;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
@Entity
@Table(name = "reservation_status_history")
@Getter
@Setter
public class ReservationStatusHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private ReservationBooking booking;

    @Enumerated(EnumType.STRING)
    private BookingStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus newStatus;

    @Column(name = "changed_by", nullable = false)
    private Long changedBy;

    @Column(name = "reason")
    private String reason;
}