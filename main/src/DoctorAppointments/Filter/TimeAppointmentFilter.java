package DoctorAppointments.Filter;

import DoctorAppointments.Domain.Appointment;

import java.util.Objects;

public class TimeAppointmentFilter implements AbstractFilter<Appointment> {
    private final String time;

    public TimeAppointmentFilter(String time) {
        this.time = time;
    }

    @Override
    public boolean accept(Appointment appointment) {
        return Objects.equals(appointment.getTime(), time);
    }
}
