package com.harmony.repository;

import com.harmony.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByClientId(Long clientId);
    List<Appointment> findByPsychologistId(Long psychologistId);
    List<Appointment> findByClientIdAndPsychologistId(Long clientId, Long psychologistId);
}