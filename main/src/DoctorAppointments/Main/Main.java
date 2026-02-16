package DoctorAppointments.Main;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Vector;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.AppointmentRepository;
import DoctorAppointments.Repository.FilesRepo.AppointmentRepoBinFile;
import DoctorAppointments.Repository.FilesRepo.AppointmentRepoTextFile;
import DoctorAppointments.Repository.FilesRepo.PatientRepoBinFile;
import DoctorAppointments.Repository.FilesRepo.PatientRepoTextFile;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Repository.PatientRepository;
import DoctorAppointments.Repository.RepositoryException;
import DoctorAppointments.UI.AppointmentApp;

public class Main {

    static boolean isPrime(int numberToCheck){

        if (numberToCheck==2)
            return true;

        if (numberToCheck <= 1 || numberToCheck % 2 == 0)
            return false;

        for (int divider = 3; divider*divider < numberToCheck; divider+=2)
            if (numberToCheck % divider == 0)
                return false;

        return true;
    }

    static void printPrimeNumbersFromInput(String[] input){

        for(String argument : input){

            try{
                int validatedInput = Integer.parseInt(argument);
                if(isPrime(validatedInput)){
                    System.out.println(validatedInput + " is prime");
                }
            }

            catch(Exception e) {
                System.out.println(" '" + argument  + "' is not a valid argument");
            }
        }

    }

    static void printMaxFromInput(String[] input){

        double max = Double.MIN_VALUE;
        for(String argument : input){

            try{
                double validatedInput = Double.parseDouble(argument);
                if(validatedInput > max){
                    max = validatedInput;
                }
            }

            catch(Exception e) {
                System.out.println(" '" + argument  + "' is not a valid argument");
            }
        }
        System.out.println(max);
    }

    static int EuclidAlgorithm(int first, int second){
        if(first == 0){
            return second;
        }
        return EuclidAlgorithm(second % first, first);
    }

    static void printGreatestCommonDivFromInput(String[] input){
        Vector<Integer> integerArray = new Vector<Integer>();

        for(String argument : input) {
            try {
                int validatedInput = Integer.parseInt(argument);
                integerArray.add(validatedInput);

            } catch (Exception e) {
                System.out.println(" '" + argument + "' is not a valid argument");
            }
        }

        int result = integerArray.getFirst();
        for (int i = 0; i < integerArray.size(); i++){
            result = EuclidAlgorithm(integerArray.get(i), result);
            if(result == 1){
                System.out.println("Greatest common divisor: 1");
                return;
            }
        }
        System.out.println("Greatest common divisor: " + result);
    }

    public static void runProblem1(String[] args){
        System.out.println("1. Print prime numbers");
        printPrimeNumbersFromInput(args);
        System.out.println("\n");

        System.out.println("2. Print the maximum value");
        printMaxFromInput(args);
        System.out.println("\n");

        System.out.println("3. Print the greatest common divisor");
        printGreatestCommonDivFromInput(args);
        System.out.println("\n");
    }

    public static IRepository<Integer, Appointment> readPropertiesAppointment(){
        IRepository<Integer,Appointment> repository = null;
        try{
            InputStream inputStream = new FileInputStream("C:\\Users\\Razvan\\IdeaProjects\\a1-iuliaburicea07\\main\\src");
            Properties properties = new Properties();
            properties.load(inputStream);

            String repoType = properties.getProperty("RepositoryType");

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
            InputStream inputStream = new FileInputStream("C:\\Users\\Razvan\\IdeaProjects\\a1-iuliaburicea07\\main\\src");
            Properties properties = new Properties();
            properties.load(inputStream);

            String repoType = properties.getProperty("RepositoryType");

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
            return repository;

        }catch (FileNotFoundException e){
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        //runProblem1(args);


        AppointmentApp app = new AppointmentApp();
        app.menu();
    }
}
