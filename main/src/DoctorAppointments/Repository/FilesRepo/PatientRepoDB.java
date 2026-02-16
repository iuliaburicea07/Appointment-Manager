package DoctorAppointments.Repository.FilesRepo;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Repository.RepositoryException;
import DoctorAppointments.Service.MyConstants;

import java.sql.*;
import java.util.ArrayList;
import java.util.Optional;

public class PatientRepoDB implements IRepository<Integer,Patient> {
    private String URL;
    private String tableName;
    private Connection connection = null;

    public PatientRepoDB(String url, String tableName){
        this.tableName=tableName;
        this.URL = url;
    }

    private void openConnection(){
        try{
            if(connection == null || connection.isClosed())
                connection = DriverManager.getConnection(this.URL);
        }catch(SQLException e){
            throw new RuntimeException(e);
        }
    }

    private void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void add(Patient insertPatient) throws RepositoryException{
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("INSERT into "+tableName+" VALUES (?,?,?,?)");
            statement.setObject(MyConstants.PATIENT_ID,insertPatient.getId());
            statement.setString(MyConstants.PATIENT_NAME,insertPatient.getName());
            statement.setString(MyConstants.PATIENT_EMAIL,insertPatient.getEmail());
            statement.setString(MyConstants.PATIENT_PHONE_NUMBER, insertPatient.getPhoneNumber());
            statement.executeUpdate();
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public Optional<Patient> delete(Integer id) {
        Optional<Patient> patientToDelete = findById(id);
        if(patientToDelete.isEmpty()){
            return Optional.empty();
        }

        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("DELETE from " + tableName + " where id = ?");
            statement.setInt(MyConstants.PATIENT_ID, id);
            statement.executeUpdate();
            return patientToDelete;

        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public void modify(Integer id, Patient updatedPatient){
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("UPDATE "+tableName+" set name = ?, email = ?, phoneNumber = ? where id = ?");
            statement.setString(1, updatedPatient.getName());
            statement.setString(2, updatedPatient.getEmail());
            statement.setString(3, updatedPatient.getPhoneNumber());
            statement.setInt(4, id);
            statement.executeUpdate();
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public int getSize() {
        return 0;
    }

    @Override
    public Optional<Patient>findById(Integer ID){
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * from "+tableName+" where id = ?");
            statement.setInt(MyConstants.PATIENT_ID, ID);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                Integer id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String email = resultSet.getString("email");
                String phoneNumber = resultSet.getString("phoneNumber");
                Patient foundPatient = new Patient(id, name, email, phoneNumber);
                closeConnection();
                return Optional.of(foundPatient);
            }else{
                closeConnection();
                return Optional.empty();
            }
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public Iterable<Patient>getAll(){
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * from Patient ORDER BY id");
            ResultSet resultSet = statement.executeQuery();
            ArrayList<Patient> list = new ArrayList<>();
            while(resultSet.next()){
                Integer id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String email = resultSet.getString("email");
                String phoneNumber = resultSet.getString("phoneNumber");
                Patient targetPatient = new Patient(id, name, email, phoneNumber);
                list.add(targetPatient);
            }
            closeConnection();
            return list;
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }
}
