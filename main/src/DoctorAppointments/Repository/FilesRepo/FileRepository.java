package DoctorAppointments.Repository.FilesRepo;
import DoctorAppointments.Domain.Identifiable;
import DoctorAppointments.Repository.MemoryRepository;

import java.util.Optional;

public abstract class FileRepository<ID, T extends Identifiable<ID>> extends MemoryRepository<ID, T> {
    protected final String fileName;

    public FileRepository(String fileName) {
        this.fileName = fileName;
        try {
            this.readFromFile();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    protected abstract void readFromFile();
    protected abstract void writeToFile();

    @Override
    public void add(T value) {
        super.add(value);
        this.writeToFile();
    }

    @Override
    public Optional<T> delete(ID id){
        Optional<T> deleted = super.delete(id);
        this.writeToFile();
        return deleted;
    }

    @Override
    public void modify(ID id, T value) {
        super.modify(id, value);
        this.writeToFile();
    }

    @Override
    public Optional<T> findById(ID id) {
        return super.findById(id);
    }

    @Override
    public Iterable<T> getAll() {
        return super.getAll();
    }

    @Override
    public int getSize() {
        return super.getSize();}
}
