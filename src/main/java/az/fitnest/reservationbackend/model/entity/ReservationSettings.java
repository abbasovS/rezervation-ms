package az.fitnest.reservationbackend.model.entity;

import az.fitnest.reservationbackend.model.enums.ApprovalMode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reservation_settings")
@Getter
@Setter
public class ReservationSettings {

    @Id
    @Column(name = "gym_id", nullable = false)
    private Long gymId;

    @Column(name = "booking_required", nullable = false)
    private Boolean bookingRequired = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_mode", nullable = false, length = 20)
    private ApprovalMode approvalMode = ApprovalMode.MANUAL;

    @Column(name = "cancellation_window_minutes", nullable = false)
    private Integer cancellationWindowMinutes = 60;

    @Column(name = "auto_close_before_minutes", nullable = false)
    private Integer autoCloseBeforeMinutes = 15;
}