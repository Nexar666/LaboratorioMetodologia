package citasmedicas.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Database {
    private static Database instance;
    
    private List<User> users;
    private List<Appointment> appointments;
    private List<Schedule> schedules;
    private User currentUser;
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    private Database() {
        users = new ArrayList<>();
        appointments = new ArrayList<>();
        schedules = new ArrayList<>();
        currentUser = null;
        
        initializeData();
    }
    
    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }
    
    private void initializeData() {
        try {
            // Usuarios de prueba
            users.add(new User("U1", "Administrador", "admin@mail.com", "admin123", "admin"));
            users.add(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
            users.add(new User("U3", "María González", "maria@mail.com", "123456", "patient"));
            
            // Fechas para horarios
            Calendar cal = Calendar.getInstance();
            Date hoy = cal.getTime();
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date manana = cal.getTime();
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date pasado = cal.getTime();
            
            // Horarios de ejemplo
            schedules.add(new Schedule("S1", "Dr. Carlos López", "Medicina General", 
                hoy, "08:00", "12:00", 30, true));
            schedules.add(new Schedule("S2", "Dra. Ana Martínez", "Pediatría", 
                hoy, "14:00", "18:00", 45, true));
            schedules.add(new Schedule("S3", "Dr. Roberto Sánchez", "Cardiología", 
                manana, "09:00", "13:00", 40, true));
            schedules.add(new Schedule("S4", "Dra. Laura Ramírez", "Dermatología", 
                manana, "15:00", "19:00", 30, true));
            schedules.add(new Schedule("S5", "Dr. Miguel Torres", "Traumatología", 
                pasado, "10:00", "14:00", 60, true));
            
            // Citas de ejemplo
            appointments.add(new Appointment("A1", "U2", "Juan Pérez", 
                "Dr. Carlos López", "Medicina General", 
                hoy, "09:30", "confirmado", "Control rutinario"));
            appointments.add(new Appointment("A2", "U3", "María González", 
                "Dra. Ana Martínez", "Pediatría", 
                manana, "15:30", "confirmado", "Vacunación"));
            appointments.add(new Appointment("A3", "U2", "Juan Pérez", 
                "Dr. Roberto Sánchez", "Cardiología", 
                pasado, "11:00", "completado", "Chequeo cardíaco"));
            
        } catch (Exception e) {
            System.out.println("Error inicializando datos: " + e.getMessage());
        }
    }
    
    // Métodos para Usuarios
    public List<User> getUsers() {
        return new ArrayList<>(users);
    }
    
    public User getUserByEmail(String email) {
        return users.stream()
            .filter(user -> user.getEmail().equalsIgnoreCase(email))
            .findFirst()
            .orElse(null);
    }
    
    public User getUserById(String id) {
        return users.stream()
            .filter(user -> user.getId().equals(id))
            .findFirst()
            .orElse(null);
    }
    
    public boolean addUser(User user) {
        if (getUserByEmail(user.getEmail()) != null) {
            return false; // Email ya existe
        }
        users.add(user);
        return true;
    }
    
    // Métodos para Citas
    public List<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }
    
    public Appointment getAppointmentById(String id) {
        return appointments.stream()
            .filter(apt -> apt.getId().equals(id))
            .findFirst()
            .orElse(null);
    }
    
    public List<Appointment> getAppointmentsByPatientId(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment apt : appointments) {
            if (apt.getPatientId().equals(patientId)) {
                result.add(apt);
            }
        }
        return result;
    }
    
    public boolean addAppointment(Appointment appointment) {
        appointments.add(appointment);
        return true;
    }
    
    public boolean updateAppointment(Appointment appointment) {
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getId().equals(appointment.getId())) {
                appointments.set(i, appointment);
                return true;
            }
        }
        return false;
    }
    
    public boolean deleteAppointment(String id) {
        return appointments.removeIf(apt -> apt.getId().equals(id));
    }
    
    // Métodos para Horarios
    public List<Schedule> getSchedules() {
        return new ArrayList<>(schedules);
    }
    
    public Schedule getScheduleById(String id) {
        return schedules.stream()
            .filter(sch -> sch.getId().equals(id))
            .findFirst()
            .orElse(null);
    }
    
    public List<Schedule> getSchedulesByDate(Date date) {
        List<Schedule> result = new ArrayList<>();
        String targetDate = dateFormat.format(date);
        
        for (Schedule sch : schedules) {
            if (dateFormat.format(sch.getDate()).equals(targetDate) && sch.isAvailable()) {
                result.add(sch);
            }
        }
        return result;
    }
    
    public boolean addSchedule(Schedule schedule) {
        schedules.add(schedule);
        return true;
    }
    
    public boolean updateSchedule(Schedule schedule) {
        for (int i = 0; i < schedules.size(); i++) {
            if (schedules.get(i).getId().equals(schedule.getId())) {
                schedules.set(i, schedule);
                return true;
            }
        }
        return false;
    }
    
    public boolean deleteSchedule(String id) {
        return schedules.removeIf(sch -> sch.getId().equals(id));
    }
    
    // Usuario actual
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    public void logout() {
        this.currentUser = null;
    }
    
    // Métodos de utilidad
    public String generateUserId() {
        return "U" + (users.size() + 1);
    }
    
    public String generateAppointmentId() {
        return "A" + (appointments.size() + 1);
    }
    
    public String generateScheduleId() {
        return "S" + (schedules.size() + 1);
    }
}