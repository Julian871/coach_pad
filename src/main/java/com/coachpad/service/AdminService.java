package com.coachpad.service;

import com.coachpad.dto.appointment.response.AppointmentResponse;
import com.coachpad.mapper.AppointmentMapper;
import com.coachpad.model.entity.AppointmentEntity;
import com.coachpad.model.entity.UserEntity;
import com.coachpad.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserService userService;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;

    @Value("${admin.target-user-id}")
    private Long targetUserId;

    public List<AppointmentResponse> getTodayAppointmentsForTrainer() {
        UserEntity user = userService.getUserByTelegramId(targetUserId);

        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.atStartOfDay();
        LocalDateTime endTime   = today.atTime(LocalTime.MAX);

        List<AppointmentEntity> appointments = appointmentRepository.findByUserIdAndDateTimeBetween(
                user.getId(),
                startTime,
                endTime
        );

        return appointmentMapper.toDtoList(appointments);
    }
}
