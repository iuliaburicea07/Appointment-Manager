package DoctorAppointments.Command;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Identifiable;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;

public class ActionRemove <ID,T extends Identifiable<ID>> implements IAction<ID,T>{
    private IRepository<ID,T> repository;
    private T element;

    public ActionRemove(IRepository<ID,T> repository, T element){
        this.repository = repository;
        this.element = element;
    }

    public void setElement(T element) {
        this.element = element;
    }

    @Override
    public void executeUndo() {
        repository.add(element);
    }
    @Override
    public void executeRedo() {
        if(element instanceof Patient || element instanceof Appointment){
            repository.delete(element.getId());
        }
    }


}
