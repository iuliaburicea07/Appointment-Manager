// java
package DoctorAppointments.Service;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Repository.FilesRepo.AppointmentRepoBinFile;
import DoctorAppointments.Repository.FilesRepo.AppointmentRepoTextFile;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class AppointmentService extends Service<Integer, Appointment>{

    public AppointmentService(IRepository<Integer, Appointment> repo) {
        super(repo);
    }

    public List<Appointment> getAppointmentsForPatient(int patientId) {
        return StreamSupport.stream(repo.getAll().spliterator(), false)
                .filter(appointment -> appointment.getPatientId() == patientId)
                .collect(Collectors.toList());
    }

    public long countAppointmentsForPatient(int patientId) {
        return StreamSupport.stream(repo.getAll().spliterator(), false)
                .filter(appointment -> appointment.getPatientId() == patientId)
                .count();
    }

    public List<Appointment> getAppointmentsBetweenDates(String firstDate, String secondDate) {
        return StreamSupport.stream(repo.getAll().spliterator(), false)
                .filter(appointment -> appointment.getDate().compareTo(firstDate) >= 0
                        && appointment.getDate().compareTo(secondDate) <= 0)
                .sorted(Comparator.comparing(Appointment::getDate))
                .collect(Collectors.toList());
    }
}
