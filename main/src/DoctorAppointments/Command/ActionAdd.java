package DoctorAppointments.Command;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Identifiable;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;

import java.net.IDN;

public class ActionAdd<ID,T extends Identifiable<ID>> implements IAction<ID,T>{
    private IRepository<ID,T> repository;
    private T element;

    public ActionAdd(IRepository<ID,T> repository, T element){
        this.repository = repository;
        this.element = element;
    }

    public void setElement(T element) {
        this.element = element;
    }

    @Override
    public void executeUndo() {
        if(element instanceof Patient || element instanceof Appointment ){
            repository.delete(element.getId());
        }

    }
    @Override
    public void executeRedo() {
        repository.add(element);
    }


}
