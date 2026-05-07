package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.request.AppointmentRequest;
import com.example.smart_healthcare.dto.response.AppointmentResponse;
import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.model.*;
import com.example.smart_healthcare.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    // CORE-05: Dat lich kham
    @Transactional
    public AppointmentResponse bookAppointment(Long patientId,
                                               AppointmentRequest request) {
        // Kiem tra khong dat lich qua khu (CORE-05)
        if (request.getAppointmentTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Khong the dat lich trong qua khu");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Bac si khong ton tai"));

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Benh nhan khong ton tai"));

        // Kiem tra slot da bi dat chua (CORE-05 - chong xung dot)
        boolean slotTaken = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentTimeAndStatusNot(
                        request.getDoctorId(),
                        request.getAppointmentTime(),
                        AppointmentStatus.CANCELLED
                );

        if (slotTaken) {
            throw new RuntimeException(
                    "Khung gio nay da duoc dat, vui long chon gio khac");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentTime(request.getAppointmentTime())
                .status(AppointmentStatus.BOOKED)
                .build();

        appointment = appointmentRepository.save(appointment);
        return mapToResponse(appointment);
    }

    // CORE-09: Huy lich hen
    @Transactional
    public void cancelAppointment(Long appointmentId, Long patientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Lich hen khong ton tai"));

        // Kiem tra lich thuoc benh nhan nay
        if (!appointment.getPatient().getUserId().equals(patientId)) {
            throw new RuntimeException("Ban khong co quyen huy lich nay");
        }

        // Chi huy duoc lich BOOKED
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new RuntimeException(
                    "Khong the huy lich o trang thai: " + appointment.getStatus());
        }

        // Kiem tra con truoc 24 gio khong (CORE-09)
        if (appointment.getAppointmentTime()
                .isBefore(LocalDateTime.now().plusHours(24))) {
            throw new RuntimeException(
                    "Chi duoc huy lich truoc 24 gio so voi gio kham");
        }

        // Cap nhat -> CANCELLED (slot tu dong duoc giai phong - CORE-09)
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    // Lay danh sach lich hen cua benh nhan
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository
                .findByPatientIdWithDetails(patientId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Lay danh sach slot con trong cua bac si trong ngay
    public List<LocalDateTime> getAvailableSlots(Long doctorId,
                                                 LocalDateTime date) {
        List<LocalDateTime> allSlots = List.of(
                date.withHour(8).withMinute(0).withSecond(0).withNano(0),
                date.withHour(8).withMinute(30).withSecond(0).withNano(0),
                date.withHour(9).withMinute(0).withSecond(0).withNano(0),
                date.withHour(9).withMinute(30).withSecond(0).withNano(0),
                date.withHour(10).withMinute(0).withSecond(0).withNano(0),
                date.withHour(10).withMinute(30).withSecond(0).withNano(0),
                date.withHour(11).withMinute(0).withSecond(0).withNano(0),
                date.withHour(11).withMinute(30).withSecond(0).withNano(0),
                date.withHour(13).withMinute(0).withSecond(0).withNano(0),
                date.withHour(13).withMinute(30).withSecond(0).withNano(0),
                date.withHour(14).withMinute(0).withSecond(0).withNano(0),
                date.withHour(14).withMinute(30).withSecond(0).withNano(0),
                date.withHour(15).withMinute(0).withSecond(0).withNano(0),
                date.withHour(15).withMinute(30).withSecond(0).withNano(0),
                date.withHour(16).withMinute(0).withSecond(0).withNano(0),
                date.withHour(16).withMinute(30).withSecond(0).withNano(0)
        );

        // Loc slot chua bi dat va chua qua
        return allSlots.stream()
                .filter(slot -> slot.isAfter(LocalDateTime.now()))
                .filter(slot -> !appointmentRepository
                        .existsByDoctorDoctorIdAndAppointmentTimeAndStatusNot(
                                doctorId,
                                slot,
                                AppointmentStatus.CANCELLED
                        ))
                .collect(Collectors.toList());
    }

    // Helper: Map Appointment -> DTO
    public AppointmentResponse mapToResponse(Appointment a) {
        String patientName = null;
        if (a.getPatient().getUserProfile() != null) {
            patientName = a.getPatient().getUserProfile().getFullName();
        }
        if (patientName == null) {
            patientName = a.getPatient().getUsername();
        }

        String doctorName = null;
        if (a.getDoctor().getUser().getUserProfile() != null) {
            doctorName = a.getDoctor().getUser().getUserProfile().getFullName();
        }
        if (doctorName == null) {
            doctorName = a.getDoctor().getUser().getUsername();
        }

        return AppointmentResponse.builder()
                .appointmentId(a.getAppointmentId())
                .appointmentTime(a.getAppointmentTime())
                .status(a.getStatus())
                .patientId(a.getPatient().getUserId())
                .patientName(patientName)
                .doctorId(a.getDoctor().getDoctorId())
                .doctorName(doctorName)
                .specialtyName(a.getDoctor().getSpecialty().getName())
                .build();
    }
}