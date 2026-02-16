package DoctorAppointments.Repository.FilesRepo;

import DoctorAppointments.Domain.Patient;
import java.io.*;
import java.util.ArrayList;

public class PatientRepoBinFile extends FileRepository<Integer, Patient> {
    public PatientRepoBinFile(String fileName) {
        super(fileName);
    }

    @Override
    protected void readFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(this.fileName))) {
            ArrayList<Patient> patients = (ArrayList<Patient>) ois.readObject();
            patients.forEach(patient -> super.add(patient));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void writeToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(this.fileName))) {
            ArrayList<Patient> patients = new ArrayList<>();
            this.getAll().forEach(patient -> patients.add(patient));
            oos.writeObject(patients);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
