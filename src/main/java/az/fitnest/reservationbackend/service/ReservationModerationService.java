package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.dto.response.ReservationBookingResponse;
import az.fitnest.reservationbackend.dto.event.ReservationLifecycleEvent;
import az.fitnest.reservationbackend.exception.BookingNotFoundException;
import az.fitnest.reservationbackend.exception.CancellationReasonRequiredException;
import az.fitnest.reservationbackend.exception.CapacityFullException;
import az.fitnest.reservationbackend.exception.ReservationException;
import az.fitnest.reservationbackend.model.entity.ReservationBooking;
import az.fitnest.reservationbackend.model.entity.ReservationSlot;
import az.fitnest.reservationbackend.model.enums.BookingStatus;
import az.fitnest.reservationbackend.repository.ReservationBookingRepository;
import az.fitnest.reservationbackend.repository.ReservationSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationModerationService {

    private final ReservationBookingRepository bookingRepository;
    private final ReservationSlotRepository slotRepository;
    private final ReservationStatusHistoryService statusHistoryService;
    private final ReservationBookingService bookingService;
    private final AuditLogService auditLogService;
    private final ReservationEventPublisher eventPublisher;
    private final NotificationService notificationService;



    @Transactional
    public ReservationBookingResponse confirm(Long gymId, Long bookingId, Long adminId) {
        ReservationBooking booking = findBookingOrThrow(gymId, bookingId);
        assertStatus(booking, BookingStatus.PENDING, "Yalnız PENDING rezervasiya təsdiqlənə bilər");

        ReservationSlot slot = booking.getSlot();

        if (slot.getOccupiedCapacity() >= slot.getMaxCapacity())
            throw new CapacityFullException();

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        slot.setOccupiedCapacity(slot.getOccupiedCapacity() + 1);
        slotRepository.save(slot);

        statusHistoryService.record(booking, oldStatus, BookingStatus.CONFIRMED, adminId, null);
        auditLogService.log("BOOKING_CONFIRMED", gymId, bookingId, adminId);
        publishLifecycleEvent("BOOKING_CONFIRMED", booking, adminId, null);
        notificationService.notifyBookingStatus(booking.getUserId(), BookingStatus.CONFIRMED.name(), "Rezervasiyanız təsdiqləndi");
        return bookingService.toResponse(booking);
    }



    @Transactional
    public ReservationBookingResponse cancel(Long gymId, Long bookingId, String reason, Long adminId) {
        if (reason == null || reason.isBlank())
            throw new CancellationReasonRequiredException();

        ReservationBooking booking = findBookingOrThrow(gymId, bookingId);

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.COMPLETED)
            throw new ReservationException("INVALID_STATUS_TRANSITION",
                    "Bu status üçün ləğv mümkün deyil", HttpStatus.BAD_REQUEST);

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(reason);
        bookingRepository.save(booking);

        if (oldStatus == BookingStatus.CONFIRMED) {
            ReservationSlot slot = booking.getSlot();
            if (slot.getOccupiedCapacity() > 0) {
                slot.setOccupiedCapacity(slot.getOccupiedCapacity() - 1);
                slotRepository.save(slot);
            }
        }

        statusHistoryService.record(booking, oldStatus, BookingStatus.CANCELLED, adminId, reason);
        auditLogService.log("BOOKING_CANCELLED", gymId, bookingId, adminId);
        publishLifecycleEvent("BOOKING_CANCELLED_BY_ADMIN", booking, adminId, reason);
        notificationService.notifyBookingStatus(booking.getUserId(), BookingStatus.CANCELLED.name(), "Rezervasiyanız admin tərəfindən ləğv edildi");
        return bookingService.toResponse(booking);
    }



    @Transactional
    public ReservationBookingResponse reject(Long gymId, Long bookingId, String reason, Long adminId) {
        ReservationBooking booking = findBookingOrThrow(gymId, bookingId);
        assertStatus(booking, BookingStatus.PENDING, "Yalnız PENDING rezervasiya rədd edilə bilər");

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(BookingStatus.REJECTED);
        bookingRepository.save(booking);

        statusHistoryService.record(booking, oldStatus, BookingStatus.REJECTED, adminId, reason);
        auditLogService.log("BOOKING_REJECTED", gymId, bookingId, adminId);
        publishLifecycleEvent("BOOKING_REJECTED", booking, adminId, reason);
        notificationService.notifyBookingStatus(booking.getUserId(), BookingStatus.REJECTED.name(), "Rezervasiyanız rədd edildi");
        return bookingService.toResponse(booking);
    }



    @Transactional
    public ReservationBookingResponse complete(Long gymId, Long bookingId, Long adminId) {
        ReservationBooking booking = findBookingOrThrow(gymId, bookingId);
        assertStatus(booking, BookingStatus.CONFIRMED, "Yalnız CONFIRMED rezervasiya tamamlana bilər");

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(BookingStatus.COMPLETED);
        bookingRepository.save(booking);

        statusHistoryService.record(booking, oldStatus, BookingStatus.COMPLETED, adminId, null);
        auditLogService.log("BOOKING_COMPLETED", gymId, bookingId, adminId);
        publishLifecycleEvent("BOOKING_COMPLETED", booking, adminId, null);
        notificationService.notifyBookingStatus(booking.getUserId(), BookingStatus.COMPLETED.name(), "Rezervasiyanız tamamlandı");
        return bookingService.toResponse(booking);
    }



    @Transactional
    public ReservationBookingResponse markNoShow(Long gymId, Long bookingId, Long adminId) {
        ReservationBooking booking = findBookingOrThrow(gymId, bookingId);
        assertStatus(booking, BookingStatus.CONFIRMED, "Yalnız CONFIRMED rezervasiya no-show edilə bilər");

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(BookingStatus.NO_SHOW);
        bookingRepository.save(booking);

        ReservationSlot slot = booking.getSlot();
        if (slot.getOccupiedCapacity() > 0) {
            slot.setOccupiedCapacity(slot.getOccupiedCapacity() - 1);
            slotRepository.save(slot);
        }

        statusHistoryService.record(booking, oldStatus, BookingStatus.NO_SHOW, adminId, null);
        auditLogService.log("BOOKING_NO_SHOW", gymId, bookingId, adminId);
        publishLifecycleEvent("BOOKING_NO_SHOW", booking, adminId, null);
        notificationService.notifyBookingStatus(booking.getUserId(), BookingStatus.NO_SHOW.name(), "Rezervasiyanız no-show kimi işarələndi");
        return bookingService.toResponse(booking);
    }



    private ReservationBooking findBookingOrThrow(Long gymId, Long bookingId) {
        return bookingRepository.findById(bookingId)
                .filter(b -> b.getSlot().getGymId().equals(gymId))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
    }

    private void assertStatus(ReservationBooking booking, BookingStatus expected, String message) {
        if (booking.getStatus() != expected)
            throw new ReservationException("INVALID_STATUS_TRANSITION", message, HttpStatus.BAD_REQUEST);
    }

    private void publishLifecycleEvent(String action, ReservationBooking booking, Long changedBy, String reason) {
        eventPublisher.publishLifecycle(ReservationLifecycleEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .timestamp(System.currentTimeMillis())
                .source("reservation-backend")
                .action(action)
                .gymId(booking.getSlot() != null ? booking.getSlot().getGymId() : null)
                .slotId(booking.getSlot() != null ? booking.getSlot().getId() : null)
                .bookingId(booking.getId())
                .userId(booking.getUserId())
                .status(booking.getStatus() != null ? booking.getStatus().name() : null)
                .reason(reason)
                .changedBy(changedBy)
                .build());
    }
}