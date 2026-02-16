package DoctorAppointments.Repository.FilesRepo;

import DoctorAppointments.Domain.Appointment;
import java.io.*;
import java.util.ArrayList;

public class AppointmentRepoBinFile extends FileRepository<Integer, Appointment>{
    public AppointmentRepoBinFile(String fileName) {
        super(fileName);
    }

    @Override
    protected void readFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(this.fileName))) {
            ArrayList<Appointment> appointments = (ArrayList<Appointment>) ois.readObject();
            appointments.forEach(appointment -> super.add(appointment));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void writeToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(this.fileName))) {
            ArrayList<Appointment> appointments = new ArrayList<>();
            this.getAll().forEach(appointment -> appointments.add(appointment));
            oos.writeObject(appointments);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
