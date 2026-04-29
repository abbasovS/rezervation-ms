package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.model.enums.BookingStatus;
import az.fitnest.reservationbackend.config.CacheConfig;
import az.fitnest.reservationbackend.repository.ReservationBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReservationStatsService {

    private final ReservationBookingRepository bookingRepository;

    @Cacheable(value = CacheConfig.BOOKING_STATS_CACHE, key = "#gymId + ':' + (#year == null ? 'all' : #year) + ':' + (#month == null ? 'all' : #month)")
    public Map<BookingStatus, Long> getStats(Long gymId, Integer year, Integer month) {
        List<Object[]> rows = bookingRepository.countByStatusForGym(gymId, year, month);

        Map<BookingStatus, Long> stats = new EnumMap<>(BookingStatus.class);
        for (BookingStatus s : BookingStatus.values()) {
            stats.put(s, 0L);
        }

        for (Object[] row : rows) {
            BookingStatus status = (BookingStatus) row[0];
            Long count = (Long) row[1];
            stats.put(status, count);
        }

        return stats;
    }

    public long getTotal(Map<BookingStatus, Long> stats) {
        return stats.values().stream().mapToLong(Long::longValue).sum();
    }
}