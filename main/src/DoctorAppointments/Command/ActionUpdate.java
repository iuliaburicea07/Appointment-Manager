package DoctorAppointments.Command;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Identifiable;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;

public class ActionUpdate <ID,T extends Identifiable<ID>> implements IAction<ID,T>{
    private IRepository<ID,T> repository;
    private T oldElement;
    private T newElement;
    private ID id;

    public ActionUpdate(IRepository<ID,T> repository, T oldElement, T newElement) {
        this.repository = repository;
        this.oldElement = oldElement;
        this.newElement = newElement;
        if(oldElement instanceof Patient || newElement instanceof Patient || oldElement instanceof Appointment || newElement instanceof Appointment){
            this.id = oldElement.getId();
        }else{
            this.id = null;
        }
    }

    public void setOldElement(T oldElement) {
        this.oldElement = oldElement;
    }

    @Override
    public void executeUndo() {
        repository.modify(id, oldElement);
    }
    @Override
    public void executeRedo() {
        repository.modify(id, newElement);
    }


}
