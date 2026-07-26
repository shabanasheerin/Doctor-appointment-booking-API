package com.appointment.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

public class SlotDtos {

    @Data
    public static class CreateSlotRequest {
        @NotNull @Future
        @Schema(type = "string", example = "2026-08-05", description = "Date in yyyy-MM-dd format")
        private LocalDate date;

        @NotNull
        @Schema(type = "string", example = "10:00:00", description = "Time in HH:mm:ss format (24-hour)")
        private LocalTime startTime;

        @NotNull
        @Schema(type = "string", example = "10:30:00", description = "Time in HH:mm:ss format (24-hour)")
        private LocalTime endTime;
    }
}