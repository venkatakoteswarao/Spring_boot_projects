package com.example.hospital.repository;

import com.example.hospital.model.Appointment;
import com.example.hospital.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorAndSlot(Doctor doctor, String slot);
    List<Appointment> findByDoctor(Doctor doctor);
}
