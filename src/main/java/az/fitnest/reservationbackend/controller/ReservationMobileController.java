package az.fitnest.reservationbackend.controller;

import az.fitnest.reservationbackend.dto.request.BookingCancelRequest;
import az.fitnest.reservationbackend.dto.request.UserBookingRequest;
import az.fitnest.reservationbackend.dto.response.ApiResponse;
import az.fitnest.reservationbackend.dto.response.ReservationBookingResponse;
import az.fitnest.reservationbackend.dto.response.ReservationSlotResponse;
import az.fitnest.reservationbackend.model.entity.ReservationSlot;
import az.fitnest.reservationbackend.model.enums.SlotStatus;
import az.fitnest.reservationbackend.security.SecurityUtil;
import az.fitnest.reservationbackend.service.ReservationBookingService;
import az.fitnest.reservationbackend.service.ReservationScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ReservationMobileController {

    private final ReservationScheduleService scheduleService;
    private final ReservationBookingService bookingService;


    @GetMapping("/api/v1/mobile/gyms/{gymId}/reservation/slots")
    public ResponseEntity<ApiResponse<List<ReservationSlotResponse>>> getOpenSlots(
            @PathVariable Long gymId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<ReservationSlotResponse> slots = scheduleService.getSlots(gymId, date, null, null)
                .stream()
                .filter(s -> s.getStatus() == SlotStatus.OPEN)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok(slots));
    }


    @PostMapping("/api/v1/mobile/reservation/bookings")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> createBooking(
            @Valid @RequestBody UserBookingRequest request) {

        Long userId = SecurityUtil.getCurrentUserId();


        ReservationSlot slot = scheduleService.findSlotById(request.getSlotId());

        ReservationBookingResponse booking = bookingService.createUserBooking(
                slot.getGymId(),
                request.getSlotId(),
                userId,
                request.getNote());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Rezervasiya yaradıldı", booking));
    }


    @GetMapping("/api/v1/mobile/reservation/bookings/my")
    public ResponseEntity<ApiResponse<Page<ReservationBookingResponse>>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Long userId = SecurityUtil.getCurrentUserId();

        Page<ReservationBookingResponse> bookings = bookingService.getBookings(
                null, null, userId, null, null, null, null, page, size);

        return ResponseEntity.ok(ApiResponse.ok(bookings));
    }


    @PatchMapping("/api/v1/mobile/reservation/bookings/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<ReservationBookingResponse>> cancelBooking(
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingCancelRequest request) {

        Long userId = SecurityUtil.getCurrentUserId();

        ReservationBookingResponse booking = bookingService.cancelUserBooking(
                bookingId, userId, request.getCancelReason());

        return ResponseEntity.ok(ApiResponse.ok("Rezervasiya ləğv edildi", booking));
    }
}