package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.dto.response.BookingDetailResponse;
import az.fitnest.reservationbackend.dto.event.ReservationLifecycleEvent;
import az.fitnest.reservationbackend.dto.response.ReservationBookingResponse;
import az.fitnest.reservationbackend.dto.response.StatusHistoryResponse;
import az.fitnest.reservationbackend.dto.response.UserSummary;
import az.fitnest.reservationbackend.exception.BookingAlreadyExistsException;
import az.fitnest.reservationbackend.exception.BookingNotFoundException;
import az.fitnest.reservationbackend.exception.CancellationReasonRequiredException;
import az.fitnest.reservationbackend.exception.CapacityFullException;
import az.fitnest.reservationbackend.exception.ReservationException;
import az.fitnest.reservationbackend.model.entity.ReservationBooking;
import az.fitnest.reservationbackend.model.entity.ReservationSettings;
import az.fitnest.reservationbackend.model.entity.ReservationSlot;
import az.fitnest.reservationbackend.model.entity.ReservationStatusHistory;
import az.fitnest.reservationbackend.model.enums.ApprovalMode;
import az.fitnest.reservationbackend.model.enums.BookingSource;
import az.fitnest.reservationbackend.model.enums.BookingStatus;
import az.fitnest.reservationbackend.model.enums.SlotStatus;
import az.fitnest.reservationbackend.repository.ReservationBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationBookingService {

    private final ReservationBookingRepository bookingRepository;
    private final ReservationScheduleService scheduleService;
    private final ReservationConfigService configService;
    private final ReservationStatusHistoryService statusHistoryService;
    private final AuditLogService auditLogService;
    private final ReservationEventPublisher eventPublisher;
    private final NotificationService notificationService;



    @Transactional
    public ReservationBookingResponse createUserBooking(Long gymId, Long slotId, Long userId, String note) {
        if (gymId == null || gymId <= 0)
            throw new ReservationException("INVALID_GYM_ID", "Yanlış gym ID", HttpStatus.BAD_REQUEST);
        if (slotId == null || slotId <= 0)
            throw new ReservationException("INVALID_SLOT_ID", "Yanlış slot ID", HttpStatus.BAD_REQUEST);
        if (userId == null || userId <= 0)
            throw new ReservationException("INVALID_USER_ID", "Yanlış istifadəçi ID", HttpStatus.BAD_REQUEST);

        ReservationSlot slot = scheduleService.findSlotOrThrow(gymId, slotId);

        if (slot.getStatus() != SlotStatus.OPEN)
            throw new ReservationException("SLOT_NOT_OPEN", "Slot açıq deyil", HttpStatus.CONFLICT);

        if (!slot.getSlotDate().isAfter(LocalDate.now().minusDays(1)))
            throw new ReservationException("SLOT_DATE_PASSED", "Keçmiş tarix üçün rezervasiya yaradıla bilməz", HttpStatus.BAD_REQUEST);

        if (slot.getOccupiedCapacity() >= slot.getMaxCapacity())
            throw new CapacityFullException();

        if (bookingRepository.existsBySlotIdAndUserIdAndStatusIn(slotId, userId,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)))
            throw new BookingAlreadyExistsException();

        ReservationSettings settings = configService.getSettings(gymId);
        BookingStatus initialStatus = settings.getApprovalMode() == ApprovalMode.AUTO
                ? BookingStatus.CONFIRMED : BookingStatus.PENDING;

        ReservationBooking booking = buildBooking(slot, userId, BookingSource.USER, initialStatus, note);
        ReservationBooking saved = bookingRepository.save(booking);

        if (initialStatus == BookingStatus.CONFIRMED) incrementCapacity(slot);

        statusHistoryService.record(saved, null, initialStatus, userId, null);
        auditLogService.log("BOOKING_CREATED", gymId, saved.getId(), userId);
        publishLifecycleEvent("BOOKING_CREATED", saved, userId, null);
        notificationService.notifyBookingStatus(saved.getUserId(), initialStatus.name(), "Rezervasiyanız yaradıldı");
        return toResponse(saved);
    }



    @Transactional
    public ReservationBookingResponse createManualBooking(Long gymId, Long slotId, Long userId,
                                                          BookingStatus status, String note, Long adminId) {
        if (gymId == null || gymId <= 0)
            throw new ReservationException("INVALID_GYM_ID", "Yanlış gym ID", HttpStatus.BAD_REQUEST);
        if (slotId == null || slotId <= 0)
            throw new ReservationException("INVALID_SLOT_ID", "Yanlış slot ID", HttpStatus.BAD_REQUEST);
        if (userId == null || userId <= 0)
            throw new ReservationException("INVALID_USER_ID", "Yanlış istifadəçi ID", HttpStatus.BAD_REQUEST);
        if (adminId == null || adminId <= 0)
            throw new ReservationException("INVALID_ADMIN_ID", "Yanlış admin ID", HttpStatus.BAD_REQUEST);

        ReservationSlot slot = scheduleService.findSlotOrThrow(gymId, slotId);

        if (slot.getStatus() != SlotStatus.OPEN)
            throw new ReservationException("SLOT_NOT_OPEN", "Slot açıq deyil", HttpStatus.CONFLICT);

        if (slot.getOccupiedCapacity() >= slot.getMaxCapacity())
            throw new CapacityFullException();

        if (bookingRepository.existsBySlotIdAndUserIdAndStatusIn(slotId, userId,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)))
            throw new BookingAlreadyExistsException();

        BookingStatus initialStatus = status != null ? status : BookingStatus.CONFIRMED;
        ReservationBooking booking = buildBooking(slot, userId, BookingSource.ADMIN, initialStatus, note);
        ReservationBooking saved = bookingRepository.save(booking);

        if (initialStatus == BookingStatus.CONFIRMED) incrementCapacity(slot);

        statusHistoryService.record(saved, null, initialStatus, adminId, "Admin tərəfindən manual əlavə");
        auditLogService.log("BOOKING_MANUAL_CREATED", gymId, saved.getId(), adminId);
        publishLifecycleEvent("BOOKING_MANUAL_CREATED", saved, adminId, "Admin tərəfindən manual əlavə");
        notificationService.notifyBookingStatus(saved.getUserId(), initialStatus.name(), "Rezervasiyanız admin tərəfindən əlavə olundu");
        return toResponse(saved);
    }



    public Page<ReservationBookingResponse> getBookings(Long gymId, BookingStatus status, Long userId,
                                                        Long slotId, Long trainerId, LocalDate dateFrom,
                                                        LocalDate dateTo, int page, int size) {
        if (page < 0)
            throw new ReservationException("INVALID_PAGE", "Səhifə 0-dan kiçik ola bilməz", HttpStatus.BAD_REQUEST);
        if (size <= 0 || size > 100)
            throw new ReservationException("INVALID_SIZE", "Size 1-100 arası olmalıdır", HttpStatus.BAD_REQUEST);

        return bookingRepository.findAllByFilter(
                gymId, status, userId, slotId, trainerId, dateFrom, dateTo,
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        ).map(this::toResponse);
    }



    public BookingDetailResponse getBookingDetail(Long gymId, Long bookingId) {
        ReservationBooking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getSlot().getGymId().equals(gymId))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        List<StatusHistoryResponse> history = statusHistoryService.getHistory(bookingId)
                .stream()
                .map(this::toHistoryResponse)
                .toList();

        return BookingDetailResponse.builder()
                .id(booking.getId())
                .slot(scheduleService.toResponse(booking.getSlot()))
                .user(UserSummary.builder().id(booking.getUserId()).fullName(null).build())
                .status(booking.getStatus())
                .bookingSource(booking.getBookingSource().name())
                .note(booking.getNote())
                .cancellationReason(booking.getCancellationReason())
                .createdAt(LocalDateTime.ofInstant(booking.getCreatedAt(), java.time.ZoneOffset.UTC))
                .statusHistory(history)
                .build();
    }



    @Transactional
    public ReservationBookingResponse cancelUserBooking(Long bookingId, Long userId, String reason) {
        if (bookingId == null || bookingId <= 0)
            throw new ReservationException("INVALID_BOOKING_ID", "Yanlış rezervasiya ID", HttpStatus.BAD_REQUEST);
        if (userId == null || userId <= 0)
            throw new ReservationException("INVALID_USER_ID", "Yanlış istifadəçi ID", HttpStatus.BAD_REQUEST);
        if (reason == null || reason.trim().isEmpty())
            throw new CancellationReasonRequiredException();

        ReservationBooking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getUserId().equals(userId))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED)
            throw new ReservationException("INVALID_STATUS_TRANSITION", "Bu status üçün ləğv mümkün deyil", HttpStatus.BAD_REQUEST);

        ReservationSettings settings = configService.getSettings(booking.getSlot().getGymId());
        java.time.LocalDateTime slotStart = booking.getSlot().getSlotDate().atTime(booking.getSlot().getStartTime());
        long minutesUntilSlot = java.time.Duration.between(java.time.LocalDateTime.now(), slotStart).toMinutes();

        if (minutesUntilSlot < settings.getCancellationWindowMinutes())
            throw new ReservationException("CANCELLATION_WINDOW_PASSED", "Ləğvetmə vaxtı keçib", HttpStatus.BAD_REQUEST);

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(reason);
        ReservationBooking saved = bookingRepository.save(booking);

        if (oldStatus == BookingStatus.CONFIRMED) decrementCapacity(booking.getSlot());

        statusHistoryService.record(saved, oldStatus, BookingStatus.CANCELLED, userId, reason);
        publishLifecycleEvent("BOOKING_CANCELLED_BY_USER", saved, userId, reason);
        notificationService.notifyBookingStatus(saved.getUserId(), BookingStatus.CANCELLED.name(), "Rezervasiyanız ləğv olundu");
        return toResponse(saved);
    }



    private ReservationBooking buildBooking(ReservationSlot slot, Long userId, BookingSource source,
                                            BookingStatus status, String note) {
        ReservationBooking booking = new ReservationBooking();
        booking.setSlot(slot);
        booking.setUserId(userId);
        booking.setBookingSource(source);
        booking.setStatus(status);
        booking.setNote(note);
        return booking;
    }

    private void incrementCapacity(ReservationSlot slot) {
        if (slot.getOccupiedCapacity() >= slot.getMaxCapacity())
            throw new ReservationException("CAPACITY_OVERFLOW", "Slot maksimum tutuma çatıb", HttpStatus.CONFLICT);
        slot.setOccupiedCapacity(slot.getOccupiedCapacity() + 1);
        scheduleService.updateSlotCapacity(slot.getGymId(), slot.getId(), slot.getOccupiedCapacity());
    }

    private void decrementCapacity(ReservationSlot slot) {
        int current = slot.getOccupiedCapacity();
        if (current <= 0)
            throw new ReservationException("CAPACITY_UNDERFLOW", "Slot tutumu 0-dan aşağı düşə bilməz", HttpStatus.INTERNAL_SERVER_ERROR);
        slot.setOccupiedCapacity(current - 1);
        scheduleService.updateSlotCapacity(slot.getGymId(), slot.getId(), slot.getOccupiedCapacity());
    }

    private StatusHistoryResponse toHistoryResponse(ReservationStatusHistory history) {
        return StatusHistoryResponse.builder()
                .oldStatus(history.getOldStatus() != null ? history.getOldStatus().name() : null)
                .newStatus(history.getNewStatus() != null ? history.getNewStatus().name() : null)
                .changedBy(history.getChangedBy() != null ? history.getChangedBy().toString() : null)
                .changedAt(LocalDateTime.ofInstant(history.getCreatedAt(), java.time.ZoneOffset.UTC))
                .reason(history.getReason())
                .build();
    }

    public ReservationBookingResponse toResponse(ReservationBooking b) {
        ReservationBookingResponse dto = new ReservationBookingResponse();
        dto.setId(b.getId());
        dto.setUserId(b.getUserId());
        dto.setSlotId(b.getSlot() != null ? b.getSlot().getId() : null);
        dto.setBookingSource(b.getBookingSource().name());
        dto.setStatus(b.getStatus().name());
        dto.setNote(b.getNote());
        dto.setCreatedAt(b.getCreatedAt());
        return dto;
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