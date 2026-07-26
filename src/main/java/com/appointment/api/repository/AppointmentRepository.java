package com.appointment.api.repository;

import com.appointment.api.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorIdAndSlot_Date(Long doctorId, LocalDate date);
    List<Appointment> findByDoctorId(Long doctorId);
}
