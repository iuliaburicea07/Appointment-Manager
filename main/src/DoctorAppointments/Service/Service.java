package DoctorAppointments.Service;

import DoctorAppointments.Command.*;
import DoctorAppointments.Domain.Identifiable;
import DoctorAppointments.Repository.IRepository;

import java.util.Optional;

public class Service<ID,T extends Identifiable<ID>> {
    protected final IRepository<ID,T> repo;
    protected ActionManager<ID, T> actionManager;

    public Service(IRepository<ID,T> repo){
        this.repo = repo;
        this.actionManager = new ActionManager<>();
    }

    public Iterable<T> getList(){
        return repo.getAll();
    }

    public int getSize(){
        return repo.getSize();
    }

//    public void add(T elem)throws ServiceException{
//        try{
//            repo.add(elem);
//        }catch (RuntimeException e){
//            throw new ServiceException("Failed to add:" + e.getMessage(), e);
//        }
//    }
    public void add(T elem)throws ServiceException{
        try{
            IAction<ID, T> action = new ActionAdd<>(repo, elem);
            actionManager.execute(action);
        }catch (RuntimeException e){
            throw new ServiceException("Failed to add:" + e.getMessage(), e);
        }
    }

    public Optional<T> getById(ID id){
        try {
            return repo.findById(id);
        } catch (RuntimeException e) {
            throw new ServiceException("Failed to get: " + e.getMessage(), e);
        }
    }

//    public void update(ID id, T elem) throws ServiceException{
//        try {
//            repo.modify(id, elem);
//        } catch (RuntimeException e) {
//            throw new ServiceException("Failed to update: " + e.getMessage(), e);
//        }
//    }

    public void update(ID id, T newElem) throws ServiceException{
        try {
            Optional<T> oldElem = repo.findById(id);
            if (oldElem.isPresent()) {
                IAction<ID, T> action = new ActionUpdate<>(repo, oldElem.get(), newElem);
                actionManager.execute(action);
            } else {
                throw new ServiceException("Element not found");
            }
        } catch (RuntimeException e) {
            throw new ServiceException("Failed to update: " + e.getMessage(), e);
        }
    }

//    public void delete(ID id) throws ServiceException{
//        try {
//            repo.delete(id);
//        } catch (RuntimeException e) {
//            throw new ServiceException("Failed to delete: " + e.getMessage(), e);
//        }
//    }

    public void delete(ID id) throws ServiceException{
        try {
            Optional<T> elem = repo.findById(id);
            if (elem.isPresent()) {
                IAction<ID, T> action = new ActionRemove<>(repo, elem.get());
                actionManager.execute(action);
            } else {
                throw new ServiceException("Element not found");
            }
        } catch (RuntimeException e) {
            throw new ServiceException("Failed to delete: " + e.getMessage(), e);
        }
    }

    public void undo() {
        actionManager.undo();
    }
    public void redo() {
        actionManager.redo();
    }
    public boolean checkUndo(){
        return actionManager.checkUndo();
    }
    public boolean checkRedo(){
        return actionManager.checkRedo();
    }
}
