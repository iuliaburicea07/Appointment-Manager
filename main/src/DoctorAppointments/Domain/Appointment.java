package DoctorAppointments.Domain;

import java.io.Serializable;

public class Appointment implements Identifiable<Integer>, Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private int patientId;
    private String date;
    private String time;

    public Appointment(int id, int patientId, String date, String time) {
        this.id = id;
        this.patientId = patientId;
        this.date = date;
        this.time = time;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String Date) {
        this.date = Date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", patient id=" + patientId +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                '}';
    }

    public String toText() {
        return id + "," + patientId + "," + date + "," + time;
    }
}
