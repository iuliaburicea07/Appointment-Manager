package DoctorAppointments.UI;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.*;
import DoctorAppointments.Repository.FilesRepo.*;
import DoctorAppointments.Filter.*;
import DoctorAppointments.Service.AppointmentService;
import DoctorAppointments.Service.MyConstants;
import DoctorAppointments.Service.PatientService;
import DoctorAppointments.Service.ServiceException;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class AppointmentApp {
    private IRepository<Integer,Appointment> appointmentIRepository;
    private IRepository<Integer,Patient> patientIRepository;
    private final Scanner scanner = new Scanner(System.in);
    boolean threads = false;

    private final AppointmentService appointmentService;
    private final PatientService patientService;

    public AppointmentApp() {
        this.appointmentIRepository = readPropertiesAppointment();
        this.patientIRepository = readPropertiesPatient();

        this.appointmentService = new AppointmentService(appointmentIRepository);
        this.patientService = new PatientService(patientIRepository);

        this.patientService.setAppointmentRepo(appointmentIRepository);
    }

    public AppointmentApp(boolean ok){
        this.threads = ok;
        this.appointmentIRepository = readPropertiesAppointment();
        this.appointmentService = new AppointmentService(appointmentIRepository);

        this.patientIRepository = new MemoryRepository<Integer, Patient>();
        this.patientService = new PatientService(patientIRepository);

        for(Patient patient : patientService.getList()){
            patientService.delete(patient.getId());
        }

        for (Integer i=0; i<100000; i++){
            if (patientService.getById(i).isEmpty()){
                Patient patient = new Patient(i,"a", "a", i.toString());
                patientService.add(patient);
            }
        }
    }

    public static IRepository<Integer, Appointment> readPropertiesAppointment(){
        IRepository<Integer,Appointment> repository = null;
        try{
            InputStream inputStream = new FileInputStream("main/src/settings.properties");
            Properties properties = new Properties();
            properties.load(inputStream);

            String repoType = properties.getProperty("Repository");

            if (repoType.equals("memory"))
            {
                repository = new AppointmentRepository();
            }

            if (repoType.equals("text"))
            {
                try{
                    String repoPath = properties.getProperty("Appointments");
                    repository = new AppointmentRepoTextFile(repoPath);
                }catch (RepositoryException e){
                    System.out.println(e.getMessage());
                }
            }
            if (repoType.equals("binary"))
            {
                try{
                    String repoPath = properties.getProperty("Appointments");
                    repository = new AppointmentRepoBinFile(repoPath);
                }catch(RepositoryException e){
                    System.out.println(e.getMessage());
                }
            }
            if(repoType.equals("database")){
                String URL = properties.getProperty("Location");
                String tableName = properties.getProperty("Appointments");
                repository = new AppointmentRepoDB(URL, tableName);
            }

            return repository;

        }catch (FileNotFoundException e){
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static IRepository<Integer, Patient> readPropertiesPatient(){
        IRepository<Integer, Patient> repository = null;
        try{
            InputStream inputStream = new FileInputStream("main/src/settings.properties");
            Properties properties = new Properties();
            properties.load(inputStream);

            String repoType = properties.getProperty("Repository");

            if (repoType.equals("memory"))
            {
                repository = new PatientRepository();
            }

            if (repoType.equals("text"))
            {
                try{
                    String repoPath = properties.getProperty("Patients");
                    repository = new PatientRepoTextFile(repoPath);
                }catch (RepositoryException e){
                    System.out.println(e.getMessage());
                }
            }
            if (repoType.equals("binary"))
            {
                try{
                    String repoPath = properties.getProperty("Patients");
                    repository = new PatientRepoBinFile(repoPath);
                }catch(RepositoryException e){
                    System.out.println(e.getMessage());
                }
            }
            if(repoType.equals("database")){
                String URL = properties.getProperty("Location");
                String tableName = properties.getProperty("Patients");
                repository = new PatientRepoDB(URL, tableName);
            }
            return repository;

        }catch (FileNotFoundException e){
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void menu() {
        while (true) {
            System.out.println("1. View appointments");
            System.out.println("2. Add appointment");
            System.out.println("3. Update appointment");
            System.out.println("4. Delete appointment");
            System.out.println("5. View patients");
            System.out.println("6. Add patient");
            System.out.println("7. Update patient");
            System.out.println("8. Delete patient");
            System.out.println("9. Filter appointments");
            System.out.println("10. Filter patients");
            System.out.println("11. Reports");
            if(this.threads){
                System.out.println("12. Delete even phone numbers (threads)");
                System.out.println("13. Delete even phone numbers (executor)");
            }else{
                System.out.println("12. Undo");
                System.out.println("13. Redo");
            }
            System.out.println("0. Exit\n");
            System.out.print("Your option: ");
            String option = scanner.nextLine();
            try {
                switch (option) {
                    case MyConstants.VIEW_APPOINTMENTS:
                        readAppointment();
                        System.out.println("\n");
                        break;
                    case MyConstants.ADD_APPOINTMENT:
                        addAppointment();
                        System.out.println("\n");
                        break;
                    case MyConstants.UPDATE_APPOINTMENT:
                        updateAppointment();
                        System.out.println("\n");
                        break;
                    case MyConstants.DELETE_APPOINTMENT:
                        deleteAppointment();
                        System.out.println("\n");
                        break;
                    case MyConstants.VIEW_PATIENTS:
                        readPatients();
                        System.out.println("\n");
                        break;
                    case MyConstants.ADD_PATIENT:
                        addPatient();
                        System.out.println("\n");
                        break;
                    case MyConstants.UPDATE_PATIENT:
                        updatePatient();
                        System.out.println("\n");
                        break;
                    case MyConstants.DELETE_PATIENT:
                        deletePatient();
                        System.out.println("\n");
                        break;
                    case MyConstants.FILTER_APPOINTMENTS:
                        filterAppointments();
                        System.out.println("\n");
                        break;
                    case MyConstants.FILTER_PATIENTS:
                        filterPatients();
                        System.out.println("\n");
                        break;
                    case MyConstants.REPORTS:
                        reports();
                        System.out.println("\n");
                        break;
                    case MyConstants.EXIT:
                        return;
                    case "12":
                        if(this.threads){deletePhoneNumbersThreads();}
                        else{
                            undo();
                            System.out.println("\n");
                            break;
                        }
                        break;
                    case "13":
                        if(this.threads){deleteEvenPhoneNumbersExecutor();}
                        else{
                            redo();
                            System.out.println("\n");
                            break;
                        }
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void readAppointment() {
        appointmentService.getList().forEach(appointment -> System.out.println(appointment.toString()));
    }

    private void readPatients() {
        patientService.getList().forEach(patient -> System.out.println(patient.toString()));
    }

    private void addAppointment() {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Patient ID: ");
            int patientId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Date: ");
            String date = scanner.nextLine();
            System.out.print("Enter Time: ");
            String time = scanner.nextLine();
            appointmentService.add(new Appointment(id, patientId, date, time));
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private void addPatient() {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Email: ");
            String email = scanner.nextLine();
            System.out.print("Enter Phone Number: ");
            String phoneNumber = scanner.nextLine();
            patientService.add(new Patient(id, name, email, phoneNumber));
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private void updateAppointment() {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            java.util.Optional<Appointment> optionalAppointment = appointmentService.getById(id);
            if (optionalAppointment.isEmpty()) {
                System.out.println("Appointment not found.");
                return;
            }
            Appointment updatedAppointment = optionalAppointment.get();
            System.out.print("EnterPatient ID: ");
            int patientId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Date: ");
            String date = scanner.nextLine();
            System.out.print("Enter Time: ");
            String time = scanner.nextLine();
            updatedAppointment.setPatientId(patientId);
            updatedAppointment.setDate(date);
            updatedAppointment.setTime(time);
            appointmentService.update(updatedAppointment.getId(),updatedAppointment);
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private void updatePatient() {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            java.util.Optional<Patient> optionalPatient = patientService.getById(id);
            if (optionalPatient.isEmpty()) {
                System.out.println("Patient not found.");
                return;
            }
            Patient updatedPatient = optionalPatient.get();
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Email: ");
            String email = scanner.nextLine();
            System.out.print("Enter Phone Number: ");
            String phoneNumber = scanner.nextLine();
            updatedPatient.setName(name);
            updatedPatient.setEmail(email);
            updatedPatient.setPhoneNumber(phoneNumber);
            patientService.update(updatedPatient.getId(), updatedPatient);
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private void deleteAppointment() {
        try {
            System.out.print("Enter ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine());
            appointmentService.delete(id);
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private void deletePatient() {
        try {
            System.out.print("Enter ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine());
            patientService.cascadeDelete(id);
//            appointmentService.getList().forEach(appointment ->{
//                if(appointment.getPatientId() == id)
//                    appointmentService.delete(appointment.getId());
//            } );
            System.out.println("Patient and related appointments deleted successfully");
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private void filterAppointments(){
        System.out.print("Filter by: \n1. Date \n2. Time \nYour option: ");
        String option = scanner.nextLine();
        AbstractFilter<Appointment> filter;

        switch (option) {
            case "1":
                System.out.print("Enter date:");
                String date = scanner.nextLine();
                filter = new DateAppointmentFilter(date);
                break;
            case "2":
                System.out.print("Enter time:");
                String time = scanner.nextLine();
                filter = new TimeAppointmentFilter(time);
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        FilteredRepo<Integer, Appointment> filteredRepo = new FilteredRepo<>(filter);
        appointmentService.getList().forEach(filteredRepo::add);


        boolean found = filteredRepo.getAll().iterator().hasNext();
        if (!found) {
            System.out.println("No appointments match the filter.");
        } else {
            filteredRepo.getAll().forEach(appointment -> System.out.println(appointment.toString()));
        }
    }

    private void filterPatients(){
        System.out.print("Filter by: \n1. Name \n2. Email \nYour option: ");
        String option = scanner.nextLine();
        AbstractFilter<Patient> filter;

        switch (option) {
            case "1":
                System.out.print("Enter name:");
                String name = scanner.nextLine();
                filter = new NamePatientFilter(name);
                break;
            case "2":
                System.out.print("Enter email:");
                String email = scanner.nextLine();
                filter = new EmailPatientFilter(email);
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        FilteredRepo<Integer, Patient> filteredRepo = new FilteredRepo<>(filter);
        patientService.getList().forEach(filteredRepo::add);

        boolean found = filteredRepo.getAll().iterator().hasNext();
        if (!found) {
            System.out.println("No patients match the filter.");
        } else {
            filteredRepo.getAll().forEach(patient -> System.out.println(patient.toString()));
        }
    }

    private void reports(){
        System.out.println("1. List appointments for a patient");
        System.out.println("2. Count appointments for a patient");
        System.out.println("3. List appointments between two dates");
        System.out.println("4. Get phone number of a patient");
        System.out.println("5. List all patient emails");
        System.out.print("Your option: ");
        String option = scanner.nextLine();

        switch (option) {
            case "1":
                System.out.print("Patient ID: ");
                int patientId = Integer.parseInt(scanner.nextLine());
                appointmentService.getAppointmentsForPatient(patientId)
                        .forEach(appointment -> System.out.println(appointment.toString()));
                break;
            case "2":
                System.out.print("Patient ID: ");
                int patientIdCount = Integer.parseInt(scanner.nextLine());
                long count = appointmentService.countAppointmentsForPatient(patientIdCount);
                System.out.println("Patient with id: " + patientIdCount + " has " + count +" appointments.");
                break;
            case "3":
                System.out.print("Start Date: ");
                String startDate = scanner.nextLine();
                System.out.print("End Date: ");
                String endDate = scanner.nextLine();
                appointmentService.getAppointmentsBetweenDates(startDate, endDate)
                        .forEach(appointment -> System.out.println(appointment.toString()));
                break;
            case "4":
                System.out.print("Patient ID: ");
                int patientIdPhone = Integer.parseInt(scanner.nextLine());
                String phoneNumber = patientService.getPhoneNumberByPatientId(patientIdPhone);
                System.out.println("Phone number: " + phoneNumber);
                break;
            case "5":
                patientService.getAllPatientEmails()
                        .forEach(email -> System.out.println(email));
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private void deleteEvenPhoneNumbersExecutor(){
        System.out.println("number of threads:");
        int threadsCount = Integer.parseInt(scanner.nextLine());
        ExecutorService executor = Executors.newFixedThreadPool(threadsCount);

        List<Patient> patientsToDelete = StreamSupport
                .stream(patientService.getList().spliterator(), false)
                .filter(patient -> {
                    String phone = patient.getPhoneNumber();
                    if (phone == null || phone.isEmpty()) return false;
                    try{
                        Integer intPhone = Integer.parseInt(phone);
                        return intPhone % 2 == 0;
                    }catch (Exception e){ return false; }
                })
                .collect(Collectors.toList());

        for (Patient patient : patientsToDelete) {
            executor.submit(() -> {
                try {
                    patientService.delete(patient.getId());
                    System.out.println("deleted patient: " + patient.getId());
                } catch (Exception e) {
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(60, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
        }
    }

    private void deletePhoneNumbersThreads(){
        System.out.println("number of threads:");
        int threadsCount = Integer.parseInt(scanner.nextLine());

        List<Patient> patientsToDelete = StreamSupport
                .stream(patientService.getList().spliterator(), false)
                .filter(patient -> {
                    String phone = patient.getPhoneNumber();
                    if (phone == null || phone.isEmpty()) return false;
                    try{
                        Integer intPhone = Integer.parseInt(phone);
                        return intPhone % 2 == 0;
                    }catch (Exception e){ return false; }
                })
                .collect(Collectors.toList());
        Thread[] threads = new Thread[threadsCount];

        for (int i = 0; i < threadsCount; i++) {
            int index = i;
            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (Patient patient : patientsToDelete){
                        try{
                            patientService.delete(patient.getId());
                            System.out.println("deleted patient: " + patient.getId());
                        }catch (Exception e){}
                    }
                }
            });
            threads[i].start();
        }
        try{
            for (Thread thread : threads){
                thread.join();
            }
        }catch (InterruptedException e){}

    }

    private void undo(){
        try {
            if (patientService.checkUndo()) {
                patientService.undo();
                System.out.println("Undo successful");
            } else if (appointmentService.checkUndo()) {
                appointmentService.undo();
                System.out.println("Undo successful");
            } else {
                System.out.println("Nothing to undo");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void redo(){
        try {
            if (patientService.checkRedo()) {
                patientService.redo();
                System.out.println("Redo successful");
            } else if (appointmentService.checkRedo()) {
                appointmentService.redo();
                System.out.println("Redo successful");
            } else {
                System.out.println("Nothing to redo");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

