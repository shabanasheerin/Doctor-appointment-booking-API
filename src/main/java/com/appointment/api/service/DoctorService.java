package com.appointment.api.service;

import com.appointment.api.dto.SlotDtos.CreateSlotRequest;
import com.appointment.api.exception.ApiException;
import com.appointment.api.model.AvailableSlot;
import com.appointment.api.model.Doctor;
import com.appointment.api.repository.AvailableSlotRepository;
import com.appointment.api.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AvailableSlotRepository slotRepository;

    public Page<Doctor> searchDoctors(String specialization, Pageable pageable) {
        if (specialization == null || specialization.isBlank()) {
            return doctorRepository.findAll(pageable);
        }
        return doctorRepository.findBySpecializationContainingIgnoreCase(specialization, pageable);
    }

    public Doctor getDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ApiException("Doctor not found", HttpStatus.NOT_FOUND));
    }

    public AvailableSlot addSlot(Long doctorId, CreateSlotRequest request) {
        Doctor doctor = getDoctor(doctorId);

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new ApiException("End time must be after start time", HttpStatus.BAD_REQUEST);
        }

        AvailableSlot slot = AvailableSlot.builder()
                .doctor(doctor)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .isBooked(false)
                .build();

        return slotRepository.save(slot);
    }

    public List<AvailableSlot> getAvailableSlots(Long doctorId, LocalDate date) {
        return slotRepository.findByDoctorIdAndDateAndIsBookedFalse(doctorId, date);
    }
}
