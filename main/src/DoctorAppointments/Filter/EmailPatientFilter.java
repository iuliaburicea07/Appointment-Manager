package DoctorAppointments.Filter;

import DoctorAppointments.Domain.Patient;

import java.util.Objects;

public class EmailPatientFilter implements AbstractFilter<Patient> {
    private final String email;

    public EmailPatientFilter(String email) {
        this.email = email;
    }

    @Override
    public boolean accept(Patient patient) {
        return Objects.equals(patient.getEmail(), email);
    }
}
