package com.appointment.api.repository;

import com.appointment.api.model.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Page<Doctor> findBySpecializationContainingIgnoreCase(String specialization, Pageable pageable);
    boolean existsByEmail(String email);
}
