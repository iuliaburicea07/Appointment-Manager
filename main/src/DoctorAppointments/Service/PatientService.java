// java
package DoctorAppointments.Service;

import DoctorAppointments.Command.CascadeRemove;
import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class PatientService extends Service<Integer, Patient> {
    private IRepository<Integer, Appointment> appointmentRepo;

    public PatientService(IRepository<Integer, Patient> repo) {
        super(repo);
    }

    public void setAppointmentRepo(IRepository<Integer, Appointment> appointmentRepo) {
        this.appointmentRepo = appointmentRepo;
    }

    public String getPhoneNumberByPatientId(int patientId) {
        return StreamSupport.stream(repo.getAll().spliterator(), false)
                .filter(patient -> patient.getId() == patientId)
                .map(Patient::getPhoneNumber)
                .findFirst()
                .orElse("Not found");
    }

    public List<String> getAllPatientEmails() {
        return StreamSupport.stream(repo.getAll().spliterator(), false)
                .map(Patient::getEmail)
                .sorted()
                .collect(Collectors.toList());
    }

    public void cascadeDelete(Integer id) throws ServiceException {
        try {
            var patient = repo.findById(id);
            if (patient.isPresent()) {
                CascadeRemove action = new CascadeRemove(repo, appointmentRepo, patient.get());
                actionManager.execute(action);
            } else {
                throw new ServiceException("Patient not found");
            }
        } catch (RuntimeException e) {
            throw new ServiceException("Failed to cascade delete: " + e.getMessage(), e);
        }
    }
}
