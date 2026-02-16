package DoctorAppointments.Repository;
import DoctorAppointments.Domain.Identifiable;

import java.util.Optional;

public interface IRepository<ID, T extends Identifiable<ID>> {
    void add(T value);
    void modify(ID id, T value);
    Optional<T> delete(ID id);
    Optional<T> findById(ID id);
    Iterable<T> getAll();
    int getSize();
    
}
