package DoctorAppointments.Repository.FilesRepo;

import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Service.MyConstants;

import java.io.*;

public class PatientRepoTextFile extends FileRepository<Integer, Patient> {
    public PatientRepoTextFile(String fileName) {
        super(fileName);
    }

    @Override
    protected void readFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(this.fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] tokens = line.split(",");
                if (tokens.length == MyConstants.PATIENT_TOKENS) {
                    try {
                        Integer id = Integer.parseInt(tokens[0].trim());
                        String name = tokens[1].trim();
                        String email = tokens[2].trim();
                        String phone = tokens[3].trim();
                        Patient p = new Patient(id, name, email, phone);
                        super.add(p);
                    } catch (NumberFormatException ex) {

                    }
                }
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
            this.getAll().forEach(patient -> {
                try {
                    bufferedWriter.write(patient.toText());
                    bufferedWriter.newLine();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}