package com.medguard.util.mapper;

import com.medguard.dto.request.AppointmentPatchRequestDto;
import com.medguard.dto.request.AppointmentRequestDto;
import com.medguard.dto.response.AppointmentResponseDto;
import com.medguard.entity.Appointment;
import com.medguard.enums.AppointmentStatus;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public AppointmentResponseDto toResponseDto(Appointment appointment) {
        return new AppointmentResponseDto(
                appointment.getId(),
                appointment.getAppointmentDate(),
                appointment.getStatus(),
                appointment.getNotes(),
                appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName(),
                appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName()
        );
    }

    public Appointment toEntity(AppointmentRequestDto dto) {
        Appointment appointment = new Appointment();
        appointment.setAppointmentDate(dto.appointmentDate());
        appointment.setStatus(dto.status() != null ? dto.status() : AppointmentStatus.PENDING);
        appointment.setNotes(dto.notes());
        return appointment;
    }

    public void updateEntity(Appointment appointment, AppointmentPatchRequestDto dto) {
        if (dto.appointmentDate() != null)
            appointment.setAppointmentDate(dto.appointmentDate());
        if (dto.status() != null)
            appointment.setStatus(dto.status());
        if (dto.notes() != null)
            appointment.setNotes(dto.notes());
    }
}