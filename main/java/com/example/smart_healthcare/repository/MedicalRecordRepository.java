package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    Optional<MedicalRecord> findByAppointmentAppointmentId(Long appointmentId);

    // Tra cứu hồ sơ y tế đầy đủ (CORE-07) - JOIN nhiều bảng
    @Query("""
        SELECT mr FROM MedicalRecord mr
        JOIN FETCH mr.appointment a
        JOIN FETCH a.doctor d
        JOIN FETCH d.user du
        JOIN FETCH mr.prescriptions p
        WHERE a.patient.userId = :patientId
        ORDER BY mr.createdAt DESC
    """)
    List<MedicalRecord> findFullRecordsByPatientId(@Param("patientId") Long patientId);
}