package com.appointment.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class BookingDtos {

    @Data
    public static class BookAppointmentRequest {
        @NotNull private Long slotId;
        @NotNull private Long patientId;
    }
}
