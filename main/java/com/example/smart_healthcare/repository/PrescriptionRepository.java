package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.enums.PrescriptionStatus;
import com.example.smart_healthcare.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    // Lấy tất cả đơn chờ cấp phát (CORE-08)
    @Query("""
        SELECT p FROM Prescription p
        JOIN FETCH p.medicalRecord mr
        JOIN FETCH mr.appointment a
        JOIN FETCH a.patient pat
        JOIN FETCH a.doctor d
        JOIN FETCH d.user du
        WHERE p.status = :status
        ORDER BY p.createdAt ASC
    """)
    List<Prescription> findByStatusWithDetails(PrescriptionStatus status);
}