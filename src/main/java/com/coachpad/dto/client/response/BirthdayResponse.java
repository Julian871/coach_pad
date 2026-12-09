package com.coachpad.dto.client.response;

import java.time.LocalDate;

public record BirthdayResponse(
        Long clientId,
        String clientName,
        String clientAvatarUrl,
        LocalDate birthDate,
        int daysUntil,
        boolean today,
        Integer age
) {}
