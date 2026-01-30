package citasmedicas.model;

import java.util.Date;

public class Schedule {
    private String id;
    private String doctorName;
    private String specialty;
    private Date date;
    private String startTime;
    private String endTime;
    private int duration; // minutos
    private boolean available;
    
    public Schedule() {
    }
    
    public Schedule(String id, String doctorName, String specialty, Date date, 
                    String startTime, String endTime, int duration, boolean available) {
        this.id = id;
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.available = available;
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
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
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
    
    public int getDuration() {
        return duration;
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    
    public boolean isAvailable() {
        return available;
    }
    
    public void setAvailable(boolean available) {
        this.available = available;
    }
    
    @Override
    public String toString() {
        return "Schedule{id='" + id + "', doctor='" + doctorName + 
               "', especialidad='" + specialty + "', fecha=" + date + 
               ", horario=" + startTime + "-" + endTime + 
               ", duración=" + duration + "min, disponible=" + available + "}";
    }
}