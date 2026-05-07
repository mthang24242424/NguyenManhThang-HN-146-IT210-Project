package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Lấy lịch hẹn của bệnh nhân (CORE-07)
    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.doctor d
        JOIN FETCH d.user du
        JOIN FETCH d.specialty s
        WHERE a.patient.userId = :patientId
        ORDER BY a.appointmentTime DESC
    """)
    List<Appointment> findByPatientIdWithDetails(@Param("patientId") Long patientId);

    // Lấy lịch chờ khám của bác sĩ
    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient p
        WHERE a.doctor.doctorId = :doctorId
        AND a.status = :status
        ORDER BY a.appointmentTime ASC
    """)
    List<Appointment> findByDoctorIdAndStatus(
            @Param("doctorId") Long doctorId,
            @Param("status") AppointmentStatus status
    );

    // Kiểm tra slot đã bị đặt chưa (CORE-05)
    boolean existsByDoctorDoctorIdAndAppointmentTimeAndStatusNot(
            Long doctorId,
            LocalDateTime appointmentTime,
            AppointmentStatus status
    );

    // Lấy lịch hẹn theo bệnh nhân và trạng thái
    List<Appointment> findByPatientUserIdAndStatus(Long patientId, AppointmentStatus status);
}