package citasmedicas.model;

import java.util.Date;

public class Appointment {
    private String id;
    private String patientId;
    private String patientName;
    private String doctorName;
    private String specialty;
    private Date date;
    private String time;
    private String status; // "confirmado", "cancelado", "completado"
    private String reason;
    
    public Appointment() {
    }
    
    public Appointment(String id, String patientId, String patientName, String doctorName, 
                      String specialty, Date date, String time, String status, String reason) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.date = date;
        this.time = time;
        this.status = status;
        this.reason = reason;
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getPatientId() {
        return patientId;
    }
    
    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }
    
    public String getPatientName() {
        return patientName;
    }
    
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
    
    public String getDoctorName() {
        return doctorName;
    }
    
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
    
    public String getSpecialty() {
        return specialty;
    }
    
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    @Override
    public String toString() {
        return "Appointment{id='" + id + "', paciente='" + patientName + 
               "', doctor='" + doctorName + "', especialidad='" + specialty + 
               "', fecha=" + date + ", hora='" + time + "', estado='" + status + "'}";
    }
}