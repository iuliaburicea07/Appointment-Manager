package DoctorAppointments.Repository.FilesRepo;
import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Service.MyConstants;

import java.io.*;

public class AppointmentRepoTextFile extends FileRepository<Integer, Appointment> {
    public AppointmentRepoTextFile(String fileName) {
        super(fileName);
    }

    @Override
    protected void readFromFile() {
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(this.fileName))) {
            String line = bufferedReader.readLine();
            while (line != null) {
                String[] tokens = line.split("[,]");
                if (tokens.length == MyConstants.APPOINTMENT_TOKENS) {
                    int id = Integer.parseInt(tokens[0].trim());
                    int patientId = Integer.parseInt(tokens[1].trim());
                    String date = tokens[2];
                    String time = tokens[3];
                    Appointment appointment = new Appointment(id, patientId, date, time);
                    super.add(appointment);
                }

                line = bufferedReader.readLine();
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void writeToFile() {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(this.fileName))) {
            this.getAll().forEach(appointment -> {
                try {
                    bufferedWriter.write(appointment.toText() + "\n");
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
