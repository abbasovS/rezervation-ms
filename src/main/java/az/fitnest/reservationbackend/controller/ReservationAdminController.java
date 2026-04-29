package az.fitnest.reservationbackend.controller;

import az.fitnest.reservationbackend.dto.request.*;
import az.fitnest.reservationbackend.dto.response.*;
import az.fitnest.reservationbackend.model.entity.*;
import az.fitnest.reservationbackend.model.enums.*;
import az.fitnest.reservationbackend.security.SecurityUtil;
import az.fitnest.reservationbackend.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/gyms/{gymId}/reservation")
@RequiredArgsConstructor
public class ReservationAdminController {

    private final ReservationConfigService configService;
    private final ReservationScheduleService scheduleService;
    private final ReservationBookingService bookingService;
    private final ReservationModerationService moderationService;
    private final ReservationStatsService statsService;
    private final ReservationTrainerBindingService trainerBindingService;

    // ─── Settings ─────────────────────────────────────────────────────────

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<ReservationSettings>> getSettings(
            @PathVariable Long gymId) {
        ReservationSettings settings = configService.getSettings(gymId);
        return ResponseEntity.ok(ApiResponse.ok(settings));
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<ReservationSettings>> updateSettings(
            @PathVariable Long gymId,
            @Valid @RequestBody ReservationSettingsRequest request) {
        ReservationSettings updated = configService.updateSettings(
                gymId,
                request.isBookingRequired(),
                ApprovalMode.valueOf(request.getApprovalMode()),
                request.getCancellationWindowMinutes(),
                request.getAutoCloseBeforeMinutes());
        return ResponseEntity.ok(ApiResponse.ok("Ayarlar yeniləndi", updated));
    }

    // ─── Types ────────────────────────────────────────────────────────────

    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<ReservationType>>> getTypes(
            @PathVariable Long gymId) {
        List<ReservationType> types = configService.getTypes(gymId);
        return ResponseEntity.ok(ApiResponse.ok(types));
    }

    @PostMapping("/types")
    public ResponseEntity<ApiResponse<ReservationType>> createType(
            @PathVariable Long gymId,
            @Valid @RequestBody ReservationTypeRequest request) {
        ReservationType created = configService.createType(
                gymId, request.getName(), request.isActive());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Növ yaradıldı", created));
    }

    @PutMapping("/types/{typeId}")
    public ResponseEntity<ApiResponse<ReservationType>> updateType(
            @PathVariable Long gymId,
            @PathVariable Long typeId,
            @Valid @RequestBody ReservationTypeRequest request) {
        ReservationType updated = configService.updateType(
                gymId, typeId, request.getName(), request.isActive());
        return ResponseEntity.ok(ApiResponse.ok("Növ yeniləndi", updated));
    }

    @DeleteMapping("/types/{typeId}")
    public ResponseEntity<ApiResponse<Void>> deleteType(
            @PathVariable Long gymId,
            @PathVariable Long typeId) {
        configService.deleteType(gymId, typeId);
        return ResponseEntity.ok(ApiResponse.message("Növ silindi"));
    }

    @PutMapping("/types/{typeId}/trainers")
    public ResponseEntity<ApiResponse<List<ReservationTypeTrainer>>> replaceTrainers(
            @PathVariable Long gymId,
            @PathVariable Long typeId,
            @Valid @RequestBody ReservationTypeTrainersRequest request) {
        List<ReservationTypeTrainer> bindings = trainerBindingService.replaceTrainers(
                gymId, typeId, request.getTrainerIds());
        return ResponseEntity.ok(ApiResponse.ok("Məşqçilər yeniləndi", bindings));
    }

    @GetMapping("/trainers/options")
    public ResponseEntity<ApiResponse<List<TrainerOptionResponse>>> getTrainerOptions(
            @PathVariable Long gymId) {
        List<TrainerOptionResponse> trainers = trainerBindingService.getTrainerOptions(gymId);
        return ResponseEntity.ok(ApiResponse.ok(trainers));
    }

    // ─── Calendar ─────────────────────────────────────────────────────────

    @GetMapping("/calendar")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCalendar(
            @PathVariable Long gymId,
            @RequestParam int month,
            @RequestParam int year) {
        List<Object[]> calendar = scheduleService.getCalendar(gymId, year, month);
        return ResponseEntity.ok(ApiResponse.ok(calendar));
    }

    // ─── Slots ────────────────────────────────────────────────────────────

    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<ReservationSlotResponse>>> getSlots(
            @PathVariable Long gymId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long reservationTypeId,
            @RequestParam(required = false) Long trainerId) {
        List<ReservationSlotResponse> slots = scheduleService.getSlots(gymId, date, reservationTypeId, trainerId);
        return ResponseEntity.ok(ApiResponse.ok(slots));
    }

    @PostMapping("/slots")
    public ResponseEntity<ApiResponse<ReservationSlotResponse>> createSlot(
            @PathVariable Long gymId,
            @Valid @RequestBody ReservationSlotRequest request) {
        ReservationSlotResponse slot = scheduleService.createSlot(
                gymId,
                request.getReservationTypeId(),
                request.getTrainerId(),
                request.getSlotDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getMaxCapacity(),
                request.getNote());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Slot yaradıldı", slot));
    }

    @PutMapping("/slots/{slotId}")
    public ResponseEntity<ApiResponse<ReservationSlotResponse>> updateSlot(
            @PathVariable Long gymId,
            @PathVariable Long slotId,
            @Valid @RequestBody ReservationSlotUpdateRequest request) {
        ReservationSlotResponse updated = scheduleService.updateSlot(
                gymId,
                slotId,
                request.getTrainerId(),
                request.getStartTime(),
                request.getEndTime(),
                request.getMaxCapacity(),
                request.getNote());
        return ResponseEntity.ok(ApiResponse.ok("Slot yeniləndi", updated));
    }

    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<ApiResponse<Void>> deleteSlot(
            @PathVariable Long gymId,
            @PathVariable Long slotId) {
        scheduleService.deleteSlot(gymId, slotId);
        return ResponseEntity.ok(ApiResponse.message("Slot silindi"));
    }

    @PatchMapping("/slots/{slotId}/status")
    public ResponseEntity<ApiResponse<ReservationSlotResponse>> changeSlotStatus(
            @PathVariable Long gymId,
            @PathVariable Long slotId,
            @Valid @RequestBody SlotStatusRequest request) {
        ReservationSlotResponse updated = scheduleService.changeSlotStatus(
                gymId, slotId, request.getStatus());
        return ResponseEntity.ok(ApiResponse.ok("Slot statusu yeniləndi", updated));
    }

    // ─── Bookings ─────────────────────────────────────────────────────────

    @GetMapping("/bookings/stats")
    public ResponseEntity<ApiResponse<Map<BookingStatus, Long>>> getStats(
            @PathVariable Long gymId,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        Map<BookingStatus, Long> stats = statsService.getStats(gymId, year, month);
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<Page<ReservationBookingResponse>>> getBookings(
            @PathVariable Long gymId,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long slotId,
            @RequestParam(required = false) Long trainerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ReservationBookingResponse> bookings = bookingService.getBookings(
                gymId, status, userId, slotId, trainerId, dateFrom, dateTo, page, size);
        return ResponseEntity.ok(ApiResponse.ok(bookings));
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<ApiResponse<BookingDetailResponse>> getBookingDetail(
            @PathVariable Long gymId,
            @PathVariable Long bookingId) {
        BookingDetailResponse booking = bookingService.getBookingDetail(gymId, bookingId);
        return ResponseEntity.ok(ApiResponse.ok(booking));
    }

    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> createManualBooking(
            @PathVariable Long gymId,
            @Valid @RequestBody ManualBookingRequest request) {
        Long adminId = SecurityUtil.getCurrentUserId();
        ReservationBookingResponse booking = bookingService.createManualBooking(
                gymId,
                request.getSlotId(),
                request.getUserId(),
                request.getStatus(),
                request.getNote(),
                adminId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Rezervasiya yaradıldı", booking));
    }

    @PatchMapping("/bookings/{bookingId}/confirm")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> confirmBooking(
            @PathVariable Long gymId,
            @PathVariable Long bookingId) {
        Long adminId = SecurityUtil.getCurrentUserId();
        ReservationBookingResponse booking = moderationService.confirm(gymId, bookingId, adminId);
        return ResponseEntity.ok(ApiResponse.ok("Rezervasiya təsdiqləndi", booking));
    }

    @PatchMapping("/bookings/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> cancelBooking(
            @PathVariable Long gymId,
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingCancelRequest request) {
        Long adminId = SecurityUtil.getCurrentUserId();
        ReservationBookingResponse booking = moderationService.cancel(
                gymId, bookingId, request.getCancelReason(), adminId);
        return ResponseEntity.ok(ApiResponse.ok("Rezervasiya ləğv edildi", booking));
    }

    @PatchMapping("/bookings/{bookingId}/reject")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> rejectBooking(
            @PathVariable Long gymId,
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingRejectRequest request) {
        Long adminId = SecurityUtil.getCurrentUserId();
        ReservationBookingResponse booking = moderationService.reject(
                gymId, bookingId, request.getReason(), adminId);
        return ResponseEntity.ok(ApiResponse.ok("Rezervasiya rədd edildi", booking));
    }

    @PatchMapping("/bookings/{bookingId}/complete")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> completeBooking(
            @PathVariable Long gymId,
            @PathVariable Long bookingId) {
        Long adminId = SecurityUtil.getCurrentUserId();
        ReservationBookingResponse booking = moderationService.complete(gymId, bookingId, adminId);
        return ResponseEntity.ok(ApiResponse.ok("Rezervasiya tamamlandı", booking));
    }

    @PatchMapping("/bookings/{bookingId}/no-show")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> noShowBooking(
            @PathVariable Long gymId,
            @PathVariable Long bookingId) {
        Long adminId = SecurityUtil.getCurrentUserId();
        ReservationBookingResponse booking = moderationService.markNoShow(gymId, bookingId, adminId);
        return ResponseEntity.ok(ApiResponse.ok("No-show işarələndi", booking));
    }
}