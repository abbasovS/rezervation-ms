package az.fitnest.reservationbackend.service;

import az.fitnest.reservationbackend.dto.response.TrainerOptionResponse;
import az.fitnest.reservationbackend.exception.ReservationException;
import az.fitnest.reservationbackend.model.entity.ReservationType;
import az.fitnest.reservationbackend.model.entity.ReservationTypeTrainer;
import az.fitnest.reservationbackend.repository.ReservationTypeTrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationTrainerBindingService {

    private final ReservationTypeTrainerRepository trainerBindingRepository;
    private final ReservationConfigService configService;
    private final AuditLogService auditLogService;


    @Transactional
    public List<ReservationTypeTrainer> replaceTrainers(Long gymId,
                                                        Long typeId,
                                                        List<Long> trainerIds) {
        // BKR-03
        if (trainerIds == null || trainerIds.isEmpty()) {
            throw new ReservationException("TRAINER_REQUIRED",
                    "Ən azı bir məşqçi seçilməlidir", HttpStatus.BAD_REQUEST);
        }


        ReservationType type = configService.findTypeOrThrow(gymId, typeId);


        trainerBindingRepository.deleteByReservationTypeId(typeId);


        List<ReservationTypeTrainer> bindings = trainerIds.stream()
                .distinct()
                .map(trainerId -> {
                    ReservationTypeTrainer binding = new ReservationTypeTrainer();
                    binding.setReservationType(type);
                    binding.setTrainerId(trainerId);
                    return binding;
                })
                .toList();

        List<ReservationTypeTrainer> saved = trainerBindingRepository.saveAll(bindings);
        auditLogService.log("TRAINERS_UPDATED", gymId, typeId);
        return saved;
    }


    public List<ReservationTypeTrainer> getTrainers(Long gymId, Long typeId) {
        configService.findTypeOrThrow(gymId, typeId);
        return trainerBindingRepository.findByReservationTypeId(typeId);
    }

    public List<TrainerOptionResponse> getTrainerOptions(Long gymId) {
        return trainerBindingRepository.findDistinctTrainerIdsByGymId(gymId)
                .stream()
                .map(trainerId -> TrainerOptionResponse.builder()
                        .id(trainerId)
                        .fullName(null)
                        .avatarUrl(null)
                        .build())
                .toList();
    }
}