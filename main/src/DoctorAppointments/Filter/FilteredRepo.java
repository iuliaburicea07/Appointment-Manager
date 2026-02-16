package DoctorAppointments.Filter;

import DoctorAppointments.Domain.Identifiable;
import DoctorAppointments.Repository.MemoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FilteredRepo<ID, T extends Identifiable<ID>> extends MemoryRepository<ID, T> {
    private final AbstractFilter<T> filter;

    public FilteredRepo(AbstractFilter<T> filter) {
        super();
        this.filter = filter;
    }

    @Override
    public Iterable<T> getAll() {
        List<T> result = new ArrayList<>();
        super.getAll().forEach(value -> {
            if (filter.accept(value)) {
                result.add(value);
            }
        });
        return result;
    }
}