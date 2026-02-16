package DoctorAppointments.Repository;

import DoctorAppointments.Domain.Identifiable;
import java.util.*;

public class MemoryRepository<ID, T extends Identifiable<ID>> implements IRepository<ID, T> {
    protected final Map<ID, T> map = new HashMap<>();

    @Override
    public void add(T value) {
        ID id = value.getId();
        if (map.containsKey(id)) {
            throw new RepositoryException("Entity with id " + id + " already exists");
        }
        map.put(value.getId(), value);
    }

    @Override
    public int getSize() {
        return map.size();
    }

    @Override
    public Optional<T> delete(ID id){
        if (!map.containsKey(id)) {
            return Optional.empty();
        }
        return Optional.of(map.remove(id));
    }

    @Override
    public void modify(ID id, T value) {
        if (!map.containsKey(id)) {
            throw new RepositoryException("Entity with id " + id + " not found");
        }
        map.put(id, value);
    }

    @Override
    public Optional<T> findById(ID id) {
        if (map.containsKey(id)) {
            return Optional.of(map.get(id));
        }
        return Optional.empty();
    }

    @Override
    public Iterable<T> getAll() {
        return map.values();
    }
}

