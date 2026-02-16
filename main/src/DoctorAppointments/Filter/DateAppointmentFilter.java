package DoctorAppointments.Filter;

import DoctorAppointments.Domain.Appointment;

import java.util.Objects;

public class DateAppointmentFilter implements AbstractFilter<Appointment> {
    private final String date;

    public DateAppointmentFilter(String date) {
        this.date = date;
    }

    @Override
    public boolean accept(Appointment appointment) {
        return Objects.equals(appointment.getDate(), date);
    }

}
