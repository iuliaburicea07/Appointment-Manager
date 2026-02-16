
import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Filter.DateAppointmentFilter;
import DoctorAppointments.Filter.FilteredRepo;
import DoctorAppointments.Filter.TimeAppointmentFilter;
import DoctorAppointments.Repository.AppointmentRepository;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Repository.RepositoryException;
import DoctorAppointments.Service.AppointmentService;
import DoctorAppointments.Service.ServiceException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentTests {
    private IRepository<Integer, Appointment> repository;
    private AppointmentService service;

    @BeforeEach
    void setUpRepo(){
        repository = new AppointmentRepository();
        service = new AppointmentService(repository);
    }

    @Test
    void testAdd() {
        repository.add(new Appointment(1, 1,  "2025.11.11", "10:00"));
        Assertions.assertEquals(1, repository.getSize());
        Assertions.assertThrows(RepositoryException.class, () -> repository.add(new Appointment(1, 6, "2025.12.12", "11:00")));
        Assertions.assertEquals(1, service.getSize());
        Assertions.assertThrows(ServiceException.class, () -> service.add(new Appointment(1, 6, "2025.12.12", "11:00")));
    }

    @Test
    void testDelete() {
        repository.add(new Appointment(1, 1,  "2025.11.11", "10:00"));
        Assertions.assertEquals(1, repository.getSize());
        Assertions.assertEquals(1, service.getSize());

        repository.delete(1);
        Assertions.assertEquals(0, repository.getSize());
        Assertions.assertEquals(0, service.getSize());

    }

    @Test
    void testModify() {
        repository.add(new Appointment(1, 1,  "2025.11.11", "10:00"));
        Assertions.assertEquals(1, repository.getSize());
        Assertions.assertEquals(1, service.getSize());

        Appointment updated = new Appointment(1, 2, "2025.12.12", "11:00");
        repository.modify(1, updated);
        Appointment firstAppointment;
        for (Appointment appointment : repository.getAll()) {
            firstAppointment = appointment;
            Assertions.assertEquals("2025.12.12", firstAppointment.getDate());
            break;
        }
        Assertions.assertThrows(RepositoryException.class, () -> repository.modify(999, updated));
        Assertions.assertThrows(ServiceException.class, () -> service.update(999, updated));
    }

    @Test
    void testGetAll() {
        Optional<Appointment> testMissingForRepository = repository.findById(999);
        Assertions.assertFalse(testMissingForRepository.isPresent());

        Optional<Appointment> TetsMissingForService = service.getById(999);
        Assertions.assertFalse(TetsMissingForService.isPresent());

        repository.add(new Appointment(1, 1, "2025.01.01", "09:00"));
        repository.add(new Appointment(2, 2, "2025.01.02", "10:00"));
        int testCountRepository = 0;
        for (Appointment appointment : repository.getAll())
            testCountRepository++;
        Assertions.assertEquals(2, testCountRepository);
        int testCountService = 0;
        for (Appointment appointment : service.getList())
            testCountService++;
        Assertions.assertEquals(2, testCountService);
    }

    @Test
    void testFilter(){
        Appointment appointmentSameDateDifferentTime = new Appointment(1, 1, "2025.11.11", "09:00");
        Appointment appointmentDifferentDateSameTime = new Appointment(2, 2, "2025.11.12", "11:00");
        Appointment appointmentSameDateSameTime = new Appointment(3, 1, "2025.11.11", "11:00");
        service.add(appointmentSameDateDifferentTime);
        service.add(appointmentDifferentDateSameTime);
        service.add(appointmentSameDateSameTime);
        Assertions.assertEquals(3, service.getSize());


        DateAppointmentFilter filterForDate20251111 = new DateAppointmentFilter("2025.11.11");
        FilteredRepo<Integer, Appointment> testReturn2AppointmentsForDateFilter = new FilteredRepo<>(filterForDate20251111);
        for (Appointment appointment : service.getList()) {
            testReturn2AppointmentsForDateFilter.add(appointment);
        }
        List<Appointment> testDate = new ArrayList<>();
        testReturn2AppointmentsForDateFilter.getAll().forEach(testDate::add);

        Assertions.assertTrue(testDate.contains(appointmentSameDateDifferentTime));
        Assertions.assertTrue(testDate.contains(appointmentSameDateSameTime));
        Assertions.assertFalse(testDate.contains(appointmentDifferentDateSameTime));


        TimeAppointmentFilter filterForTime1100 = new TimeAppointmentFilter("11:00");
        FilteredRepo<Integer, Appointment> testReturn2AppointmentsForTimeFilter = new FilteredRepo<>(filterForTime1100);
        for (Appointment appointment : service.getList()) {
            testReturn2AppointmentsForTimeFilter.add(appointment);
        }
        List<Appointment> testTime = new ArrayList<>();
        testReturn2AppointmentsForTimeFilter.getAll().forEach(testTime::add);

        Assertions.assertTrue(testTime.contains(appointmentDifferentDateSameTime));
        Assertions.assertTrue(testTime.contains(appointmentSameDateSameTime));
        Assertions.assertFalse(testTime.contains(appointmentSameDateDifferentTime));
    }
}
