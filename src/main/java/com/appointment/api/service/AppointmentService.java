package com.appointment.api.service;

import com.appointment.api.dto.BookingDtos.BookAppointmentRequest;
import com.appointment.api.exception.ApiException;
import com.appointment.api.model.Appointment;
import com.appointment.api.model.AvailableSlot;
import com.appointment.api.model.Patient;
import com.appointment.api.repository.AppointmentRepository;
import com.appointment.api.repository.AvailableSlotRepository;
import com.appointment.api.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AvailableSlotRepository slotRepository;
    private final PatientRepository patientRepository;
    private final NotificationService notificationService;

    /**
     * Books an appointment.
     * Uses a pessimistic DB lock on the slot row so that if two patients try to
     * book the same slot at the exact same millisecond, only one succeeds and
     * the second gets a clean "already booked" error instead of a double-booking bug.
     */
    @Transactional
    public Appointment bookAppointment(BookAppointmentRequest request) {
        AvailableSlot slot = slotRepository.findByIdForUpdate(request.getSlotId());

        if (slot == null) {
            throw new ApiException("Slot not found", HttpStatus.NOT_FOUND);
        }
        if (slot.isBooked()) {
            throw new ApiException("This slot is already booked. Please choose another.", HttpStatus.CONFLICT);
        }

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ApiException("Patient not found", HttpStatus.NOT_FOUND));

        slot.setBooked(true);
        slotRepository.save(slot);

        Appointment appointment = Appointment.builder()
                .doctor(slot.getDoctor())
                .patient(patient)
                .slot(slot)
                .status(Appointment.Status.BOOKED)
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        notificationService.sendBookingConfirmation(patient.getEmail(), saved);

        return saved;
    }

    @Transactional
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getStatus() == Appointment.Status.CANCELLED) {
            throw new ApiException("Appointment is already cancelled", HttpStatus.BAD_REQUEST);
        }

        appointment.setStatus(Appointment.Status.CANCELLED);
        appointment.getSlot().setBooked(false); // free up the slot for someone else
        slotRepository.save(appointment.getSlot());
        Appointment saved = appointmentRepository.save(appointment);

        notificationService.sendCancellationNotice(appointment.getPatient().getEmail(), saved);

        return saved;
    }

    public Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ApiException("Appointment not found", HttpStatus.NOT_FOUND));
    }

    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getDoctorAppointmentsByDate(Long doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndSlot_Date(doctorId, date);
    }

    @Transactional
    public Appointment markCompleted(Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        appointment.setStatus(Appointment.Status.COMPLETED);
        return appointmentRepository.save(appointment);
    }
}
