package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.dto.response.ReservationSlotResponse;
import az.fitnest.reservationbackend.dto.response.TrainerSummary;
import az.fitnest.reservationbackend.exception.ReservationException;
import az.fitnest.reservationbackend.model.entity.ReservationBooking;
import az.fitnest.reservationbackend.model.entity.ReservationSlot;
import az.fitnest.reservationbackend.model.entity.ReservationType;
import az.fitnest.reservationbackend.model.enums.BookingStatus;
import az.fitnest.reservationbackend.model.enums.SlotStatus;
import az.fitnest.reservationbackend.config.CacheConfig;
import az.fitnest.reservationbackend.repository.ReservationBookingRepository;
import az.fitnest.reservationbackend.repository.ReservationSlotRepository;
import az.fitnest.reservationbackend.repository.ReservationTypeTrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationScheduleService {

    private final ReservationSlotRepository slotRepository;
    private final ReservationBookingRepository bookingRepository;
    private final ReservationConfigService configService;
    private final ReservationTypeTrainerRepository trainerRepository;
    private final AuditLogService auditLogService;


    @Cacheable(value = CacheConfig.CALENDAR_CACHE, key = "#gymId + ':' + #year + ':' + #month")
    public List<Object[]> getCalendar(Long gymId, int year, int month) {
        return slotRepository.countSlotsByDateForMonth(gymId, year, month);
    }


    @Cacheable(value = CacheConfig.SLOTS_CACHE,
            key = "#gymId + ':' + #date + ':' + (#reservationTypeId == null ? 'all' : #reservationTypeId) + ':' + (#trainerId == null ? 'all' : #trainerId)")
    public List<ReservationSlotResponse> getSlots(Long gymId,
                                                  LocalDate date,
                                                  Long reservationTypeId,
                                                  Long trainerId) {
        return slotRepository.findAllByGymIdAndSlotDateWithType(gymId, date)
                .stream()
                .filter(slot -> reservationTypeId == null
                        || (slot.getReservationType() != null
                        && reservationTypeId.equals(slot.getReservationType().getId())))
                .filter(slot -> trainerId == null || trainerId.equals(slot.getTrainerId()))
                .map(this::toResponse)
                .toList();
    }



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public ReservationSlotResponse createSlot(Long gymId,
                                              Long reservationTypeId,
                                              Long trainerId,
                                              LocalDate slotDate,
                                              LocalTime startTime,
                                              LocalTime endTime,
                                              Integer maxCapacity,
                                              String note) {

        if (!startTime.isBefore(endTime)) {
            throw new ReservationException("INVALID_TIME_RANGE",
                    "Başlama vaxtı bitmə vaxtından kiçik olmalıdır", HttpStatus.BAD_REQUEST);
        }

        if (slotDate.isBefore(LocalDate.now())) {
            throw new ReservationException("INVALID_SLOT_DATE",
                    "Tarix keçmiş ola bilməz", HttpStatus.BAD_REQUEST);
        }

        ReservationType type = configService.findTypeOrThrow(gymId, reservationTypeId);
        validateTrainerBinding(type.getId(), trainerId);

        if (slotRepository.existsOverlappingSlot(gymId, trainerId, slotDate, startTime, endTime, null)) {
            throw new ReservationException("SLOT_OVERLAP",
                    "Məşqçi üçün üst-üstə düşən digər slot mövcuddur", HttpStatus.CONFLICT);
        }

        ReservationSlot slot = new ReservationSlot();
        slot.setGymId(gymId);
        slot.setReservationType(type);
        slot.setTrainerId(trainerId);
        slot.setSlotDate(slotDate);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setMaxCapacity(maxCapacity);
        slot.setOccupiedCapacity(0);
        slot.setStatus(SlotStatus.OPEN);
        slot.setNote(note);

        ReservationSlot saved = slotRepository.save(slot);
        auditLogService.log("SLOT_CREATED", gymId, saved.getId());
        return toResponse(saved);
    }



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public ReservationSlotResponse updateSlot(Long gymId,
                                              Long slotId,
                                              Long trainerId,
                                              LocalTime startTime,
                                              LocalTime endTime,
                                              Integer maxCapacity,
                                              String note) {
        ReservationSlot slot = findSlotOrThrow(gymId, slotId);

        LocalTime newStart = startTime != null ? startTime : slot.getStartTime();
        LocalTime newEnd = endTime != null ? endTime : slot.getEndTime();

        if (!newStart.isBefore(newEnd)) {
            throw new ReservationException("INVALID_TIME_RANGE",
                    "Başlama vaxtı bitmə vaxtından kiçik olmalıdır", HttpStatus.BAD_REQUEST);
        }

        Long newTrainerId = trainerId != null ? trainerId : slot.getTrainerId();
        validateTrainerBinding(slot.getReservationType().getId(), newTrainerId);

        if (slotRepository.existsOverlappingSlot(gymId, newTrainerId, slot.getSlotDate(), newStart, newEnd, slotId)) {
            throw new ReservationException("SLOT_OVERLAP",
                    "Məşqçi üçün üst-üstə düşən digər slot mövcuddur", HttpStatus.CONFLICT);
        }

        if (trainerId != null) slot.setTrainerId(trainerId);
        if (startTime != null) slot.setStartTime(startTime);
        if (endTime != null) slot.setEndTime(endTime);
        if (maxCapacity != null) {
            if (maxCapacity < 1) {
                throw new ReservationException("INVALID_CAPACITY",
                        "Maksimum yer sayı 1-dən kiçik ola bilməz", HttpStatus.BAD_REQUEST);
            }
            slot.setMaxCapacity(maxCapacity);
        }
        if (note != null) slot.setNote(note);

        ReservationSlot saved = slotRepository.save(slot);
        auditLogService.log("SLOT_UPDATED", gymId, slotId);
        return toResponse(saved);
    }



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public void deleteSlot(Long gymId, Long slotId) {
        ReservationSlot slot = findSlotOrThrow(gymId, slotId);

        List<ReservationBooking> activeBookings = bookingRepository.findAllBySlotIdAndStatusIn(
                slotId, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));

        for (ReservationBooking booking : activeBookings) {
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancellationReason("Slot silindi");
            bookingRepository.save(booking);
        }

        slot.setStatus(SlotStatus.CANCELLED);
        slotRepository.save(slot);
        auditLogService.log("SLOT_DELETED", gymId, slotId);
    }



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public ReservationSlotResponse changeSlotStatus(Long gymId, Long slotId, SlotStatus newStatus) {
        ReservationSlot slot = findSlotOrThrow(gymId, slotId);
        slot.setStatus(newStatus);
        ReservationSlot saved = slotRepository.save(slot);
        auditLogService.log("SLOT_STATUS_CHANGED", gymId, slotId);
        return toResponse(saved);
    }



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public void updateSlotCapacity(Long gymId, Long slotId, int newOccupiedCapacity) {
        ReservationSlot slot = findSlotOrThrow(gymId, slotId);
        slot.setOccupiedCapacity(newOccupiedCapacity);
        slotRepository.save(slot);
    }



    public ReservationSlot findSlotOrThrow(Long gymId, Long slotId) {
        return slotRepository.findById(slotId)
                .filter(s -> s.getGymId().equals(gymId))
                .orElseThrow(() -> new ReservationException("SLOT_NOT_FOUND",
                        "Slot tapılmadı: " + slotId, HttpStatus.NOT_FOUND));
    }

    public ReservationSlot findSlotById(Long slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new ReservationException("SLOT_NOT_FOUND",
                        "Slot tapılmadı: " + slotId, HttpStatus.NOT_FOUND));
    }

    private void validateTrainerBinding(Long typeId, Long trainerId) {
        if (!trainerRepository.existsByReservationTypeIdAndTrainerId(typeId, trainerId)) {
            throw new ReservationException("TRAINER_NOT_BOUND_TO_TYPE",
                    "Seçilmiş məşqçi bu rezervasiya növünə bağlı deyil", HttpStatus.BAD_REQUEST);
        }
    }



    public ReservationSlotResponse toResponse(ReservationSlot slot) {
        return ReservationSlotResponse.builder()
                .id(slot.getId())
                .gymId(slot.getGymId())
                .reservationTypeId(slot.getReservationType() != null
                        ? slot.getReservationType().getId() : null)
                .reservationTypeName(slot.getReservationType() != null
                        ? slot.getReservationType().getName() : null)
                .trainer(TrainerSummary.builder()
                        .id(slot.getTrainerId())
                        .fullName(null)
                        .build())
                .slotDate(slot.getSlotDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .maxCapacity(slot.getMaxCapacity())
                .occupiedCapacity(slot.getOccupiedCapacity())
                .status(slot.getStatus())
                .note(slot.getNote())
                .build();
    }
}