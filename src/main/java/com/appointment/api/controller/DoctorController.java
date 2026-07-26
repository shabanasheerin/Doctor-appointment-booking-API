package com.appointment.api.controller;

import com.appointment.api.dto.SlotDtos.CreateSlotRequest;
import com.appointment.api.model.AvailableSlot;
import com.appointment.api.model.Doctor;
import com.appointment.api.service.DoctorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<Page<Doctor>> searchDoctors(
            @RequestParam(required = false) String specialization,
            Pageable pageable) {
        return ResponseEntity.ok(doctorService.searchDoctors(specialization, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctor(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctor(id));
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @PostMapping("/{id}/slots")
    public ResponseEntity<AvailableSlot> addSlot(@PathVariable Long id,
                                                  @Valid @RequestBody CreateSlotRequest request) {
        return ResponseEntity.ok(doctorService.addSlot(id, request));
    }

    @GetMapping("/{id}/slots")
    public ResponseEntity<List<AvailableSlot>> getAvailableSlots(
            @PathVariable Long id,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(doctorService.getAvailableSlots(id, date));
    }
}
