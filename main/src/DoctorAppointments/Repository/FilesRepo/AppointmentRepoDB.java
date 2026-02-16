package DoctorAppointments.Repository.FilesRepo;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Repository.RepositoryException;
import DoctorAppointments.Service.MyConstants;

import java.sql.*;
import java.util.ArrayList;
import java.util.Optional;

public class AppointmentRepoDB implements IRepository<Integer, Appointment> {
    private String URL;
    private String tableName;
    private Connection connection = null;

    public AppointmentRepoDB(String url, String tableName){
        this.tableName = tableName;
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
    public int getSize() {
        return 0;
    }

    @Override
    public void add(Appointment insertAppointment) throws RepositoryException{
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("INSERT into " + tableName + " VALUES (?,?,?,?)");
            statement.setObject(MyConstants.APPOINTMENT_ID,insertAppointment.getId());
            statement.setInt(MyConstants.APPOINTMENT_PATIENTID,insertAppointment.getPatientId());
            statement.setString(MyConstants.APPOINTMENT_DATE,insertAppointment.getDate());
            statement.setString(MyConstants.APPOINTMENT_TIME, insertAppointment.getTime());
            statement.executeUpdate();
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public Optional<Appointment> delete(Integer id) {
        Optional<Appointment> appointmentToDelete = findById(id);
        if(appointmentToDelete.isEmpty()){
            return Optional.empty();
        }

        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("DELETE from " + tableName + " where id = ?");
            statement.setInt(MyConstants.APPOINTMENT_ID, id);
            statement.executeUpdate();
            return appointmentToDelete;

        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public void modify(Integer id, Appointment updatedAppointment){
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("UPDATE " + tableName + " set patientId = ?, date = ?, time = ? where id = ?");
            statement.setInt(1, updatedAppointment.getPatientId());
            statement.setString(2, updatedAppointment.getDate());
            statement.setString(3, updatedAppointment.getTime());
            statement.setInt(4, id);
            statement.executeUpdate();
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally{
            closeConnection();
        }
    }

    @Override
    public Optional<Appointment>findById(Integer ID){
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * from " + tableName + " where id = ?");
            statement.setInt(MyConstants.APPOINTMENT_ID, ID);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                Integer id = resultSet.getInt("id");
                int patientId = resultSet.getInt("patientId");
                String date = resultSet.getString("date");
                String time = resultSet.getString("time");
                Appointment targerAppointment = new Appointment(id, patientId, date,time);
                closeConnection();
                return Optional.of(targerAppointment);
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
    public Iterable<Appointment>getAll(){
        openConnection();
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * from " + tableName);
            ResultSet resultSet = statement.executeQuery();
            ArrayList<Appointment> list = new ArrayList<>();
            while(resultSet.next()){
                Integer id = resultSet.getInt("id");
                int patientId = resultSet.getInt("patientId");
                String date = resultSet.getString("date");
                String time = resultSet.getString("time");
                Appointment appointment = new Appointment(id, patientId, date,time);
                list.add(appointment);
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
