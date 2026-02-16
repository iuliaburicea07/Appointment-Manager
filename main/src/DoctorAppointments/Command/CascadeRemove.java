package DoctorAppointments.Command;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;

import java.util.ArrayList;
import java.util.List;

public class CascadeRemove implements IAction<Integer, Patient>{
    private IRepository<Integer, Patient> patientRepository;
    private IRepository<Integer, Appointment> appointmentRepository;
    private Patient patient;
    private List<Appointment> listOfAppointments;

    public CascadeRemove(IRepository<Integer, Patient> patientRepository, IRepository<Integer, Appointment> appointmentRepository, Patient patient) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.patient = patient;
        this.listOfAppointments = new ArrayList<>();

        for (Appointment appointment : appointmentRepository.getAll()) {
            if (appointment.getPatientId().equals(patient.getId())) {
                listOfAppointments.add(appointment);
            }
        }
    }

    @Override
    public void executeUndo(){
        patientRepository.add(patient);
        for(Appointment appointment : listOfAppointments){
            appointmentRepository.add(appointment);
        }
    }

    @Override
    public void executeRedo(){
        for (Appointment appointment : listOfAppointments) {
            appointmentRepository.delete(appointment.getId());
        }
        patientRepository.delete(patient.getId());
    }
}
