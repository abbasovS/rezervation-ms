package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.exception.ReservationException;
import az.fitnest.reservationbackend.model.entity.ReservationSettings;
import az.fitnest.reservationbackend.model.entity.ReservationType;
import az.fitnest.reservationbackend.model.enums.ApprovalMode;
import az.fitnest.reservationbackend.repository.ReservationSettingsRepository;
import az.fitnest.reservationbackend.repository.ReservationTypeRepository;
import az.fitnest.reservationbackend.config.CacheConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationConfigService {

    private final ReservationSettingsRepository settingsRepository;
    private final ReservationTypeRepository typeRepository;
    private final AuditLogService auditLogService;



    @Cacheable(value = CacheConfig.SETTINGS_CACHE, key = "#gymId")
    public ReservationSettings getSettings(Long gymId) {
        return settingsRepository.findByGymId(gymId)
                .orElseGet(() -> createDefaultSettings(gymId));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SETTINGS_CACHE, key = "#gymId"),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public ReservationSettings updateSettings(Long gymId,
                                              Boolean bookingRequired,
                                              ApprovalMode approvalMode,
                                              Integer cancellationWindowMinutes,
                                              Integer autoCloseBeforeMinutes) {
        ReservationSettings settings = settingsRepository.findByGymId(gymId)
                .orElseGet(() -> createDefaultSettings(gymId));

        if (bookingRequired != null) settings.setBookingRequired(bookingRequired);
        if (approvalMode != null) settings.setApprovalMode(approvalMode);
        if (cancellationWindowMinutes != null) settings.setCancellationWindowMinutes(cancellationWindowMinutes);
        if (autoCloseBeforeMinutes != null) settings.setAutoCloseBeforeMinutes(autoCloseBeforeMinutes);

        ReservationSettings saved = settingsRepository.save(settings);
        auditLogService.log("SETTINGS_UPDATED", gymId, null);
        return saved;
    }



    @Cacheable(value = CacheConfig.TYPES_CACHE, key = "#gymId")
    public List<ReservationType> getTypes(Long gymId) {
        return typeRepository.findByGymId(gymId);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.TYPES_CACHE, key = "#gymId"),
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true)
    })
    public ReservationType createType(Long gymId, String name, Boolean isActive) {
        // VLD-01: eyni adlı növ mövcuddurmu
        if (typeRepository.existsByGymIdAndNameIgnoreCase(gymId, name)) {
            throw new ReservationException("TYPE_NAME_DUPLICATE",
                    "Bu adda rezervasiya növü artıq mövcuddur", HttpStatus.CONFLICT);
        }

        ReservationType type = new ReservationType();
        type.setGymId(gymId);
        type.setName(name);
        type.setIsActive(isActive != null ? isActive : true);

        ReservationType saved = typeRepository.save(type);
        auditLogService.log("TYPE_CREATED", gymId, saved.getId());
        return saved;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.TYPES_CACHE, key = "#gymId"),
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true)
    })
    public ReservationType updateType(Long gymId, Long typeId, String name, Boolean isActive) {
        ReservationType type = findTypeOrThrow(gymId, typeId);

        if (name != null && !name.equalsIgnoreCase(type.getName())) {
            if (typeRepository.existsByGymIdAndNameIgnoreCase(gymId, name)) {
                throw new ReservationException("TYPE_NAME_DUPLICATE",
                        "Bu adda rezervasiya növü artıq mövcuddur", HttpStatus.CONFLICT);
            }
            type.setName(name);
        }

        if (isActive != null) type.setIsActive(isActive);

        ReservationType saved = typeRepository.save(type);
        auditLogService.log("TYPE_UPDATED", gymId, typeId);
        return saved;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.TYPES_CACHE, key = "#gymId"),
            @CacheEvict(value = CacheConfig.SLOTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.CALENDAR_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.BOOKING_STATS_CACHE, allEntries = true)
    })
    public void deleteType(Long gymId, Long typeId) {
        ReservationType type = findTypeOrThrow(gymId, typeId);


        if (typeRepository.hasActiveSlots(typeId)) {
            throw new ReservationException("TYPE_HAS_ACTIVE_SLOTS",
                    "Aktiv slot olan növ silinə bilməz", HttpStatus.CONFLICT);
        }

        type.setIsActive(false);
        typeRepository.save(type);
        auditLogService.log("TYPE_DELETED", gymId, typeId);
    }



    public ReservationType findTypeOrThrow(Long gymId, Long typeId) {
        return typeRepository.findByIdAndGymId(typeId, gymId)
                .orElseThrow(() -> new ReservationException("RESERVATION_TYPE_NOT_FOUND",
                        "Rezervasiya növü tapılmadı: " + typeId, HttpStatus.NOT_FOUND));
    }

    private ReservationSettings createDefaultSettings(Long gymId) {
        ReservationSettings s = new ReservationSettings();
        s.setGymId(gymId);
        s.setBookingRequired(true);
        s.setApprovalMode(ApprovalMode.MANUAL);
        s.setCancellationWindowMinutes(60);
        s.setAutoCloseBeforeMinutes(15);
        return settingsRepository.save(s);
    }
}