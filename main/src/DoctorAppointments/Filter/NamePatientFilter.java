package DoctorAppointments.Filter;

import DoctorAppointments.Domain.Patient;

import java.util.Objects;

public class NamePatientFilter implements AbstractFilter<Patient> {
    private final String name;

    public NamePatientFilter(String name) {
        this.name = name;
    }

    @Override
    public boolean accept(Patient patient) {
        return Objects.equals(patient.getName(), name);
    }
}
