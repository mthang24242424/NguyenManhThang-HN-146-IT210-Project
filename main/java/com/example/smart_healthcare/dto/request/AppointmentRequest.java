package com.example.smart_healthcare.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentRequest {

    @NotNull(message = "Vui long chon bac si")
    private Long doctorId;

    @NotNull(message = "Vui long chon thoi gian kham")
    private LocalDateTime appointmentTime;

    @Size(max = 500, message = "Ly do khong qua 500 ky tu")
    private String reason;

    // Getter tuong minh de tranh loi Lombok annotation processing
    public Long getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public String getReason() {
        return reason;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}