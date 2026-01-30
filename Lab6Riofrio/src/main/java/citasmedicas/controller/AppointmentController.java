package citasmedicas.controller;

import citasmedicas.model.Appointment;
import citasmedicas.model.Schedule;
import citasmedicas.model.User;
import citasmedicas.model.Database;
import citasmedicas.util.Constants;
import citasmedicas.util.DateUtil;
//import citasmedicas.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentController {
    private Database database;
    
    public AppointmentController() {
        this.database = Database.getInstance();
    }
    
    // Crear nueva cita
    public boolean createAppointment(String scheduleId, String time, String reason) {
        User currentUser = database.getCurrentUser();
        if (currentUser == null || !"patient".equals(currentUser.getRole())) {
            System.out.println("Debes ser paciente para agendar citas");
            return false;
        }
        
        Schedule schedule = database.getScheduleById(scheduleId);
        if (schedule == null) {
            System.out.println("Horario no encontrado");
            return false;
        }
        
        if (!schedule.isAvailable()) {
            System.out.println("Este horario no está disponible");
            return false;
        }
        
        if (!isValidAppointmentTime(schedule, time)) {
            System.out.println("Hora no válida para este horario");
            return false;
        }
        
        // Verificar si ya existe una cita en ese horario
        if (hasExistingAppointment(schedule.getDate(), time, schedule.getDoctorName())) {
            System.out.println("Ya existe una cita en ese horario");
            return false;
        }
        
        // Crear la cita
        String id = database.generateAppointmentId();
        Appointment appointment = new Appointment(
            id,
            currentUser.getId(),
            currentUser.getNombre(),
            schedule.getDoctorName(),
            schedule.getSpecialty(),
            schedule.getDate(),
            time,
            Constants.STATUS_CONFIRMED,
            reason
        );
        
        return database.addAppointment(appointment);
    }
    
    // Cancelar cita
    public boolean cancelAppointment(String appointmentId) {
        Appointment appointment = database.getAppointmentById(appointmentId);
        if (appointment == null) {
            System.out.println("Cita no encontrada");
            return false;
        }
        
        User currentUser = database.getCurrentUser();
        if (!appointment.getPatientId().equals(currentUser.getId()) && !"admin".equals(currentUser.getRole())) {
            System.out.println("No tienes permiso para cancelar esta cita");
            return false;
        }
        
        appointment.setStatus(Constants.STATUS_CANCELLED);
        return database.updateAppointment(appointment);
    }
    
    // Reprogramar cita
    public boolean rescheduleAppointment(String appointmentId, Date newDate, String newTime) {
        Appointment appointment = database.getAppointmentById(appointmentId);
        if (appointment == null) {
            System.out.println("Cita no encontrada");
            return false;
        }
        
        User currentUser = database.getCurrentUser();
        if (!appointment.getPatientId().equals(currentUser.getId())) {
            System.out.println("No tienes permiso para reprogramar esta cita");
            return false;
        }
        
        if (DateUtil.isPastDate(newDate)) {
            System.out.println("No puedes reprogramar a una fecha pasada");
            return false;
        }
        
        appointment.setDate(newDate);
        appointment.setTime(newTime);
        return database.updateAppointment(appointment);
    }
    
    // Completar cita (para admin)
    public boolean completeAppointment(String appointmentId) {
        if (!isAdminUser()) {
            System.out.println("Solo administradores pueden completar citas");
            return false;
        }
        
        Appointment appointment = database.getAppointmentById(appointmentId);
        if (appointment == null) {
            System.out.println("Cita no encontrada");
            return false;
        }
        
        appointment.setStatus(Constants.STATUS_COMPLETED);
        return database.updateAppointment(appointment);
    }
    
    // Obtener citas del usuario actual
    public List<Appointment> getUserAppointments() {
        User currentUser = database.getCurrentUser();
        if (currentUser == null) {
            return List.of();
        }
        
        return database.getAppointmentsByPatientId(currentUser.getId());
    }
    
    // Obtener citas próximas
    public List<Appointment> getUpcomingAppointments() {
        User currentUser = database.getCurrentUser();
        if (currentUser == null) {
            return List.of();
        }
        
        Date today = new Date();
        return database.getAppointmentsByPatientId(currentUser.getId()).stream()
            .filter(apt -> apt.getStatus().equals(Constants.STATUS_CONFIRMED))
            .filter(apt -> !apt.getDate().before(today))
            .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
            .collect(Collectors.toList());
    }
    
    // Obtener historial de citas
    public List<Appointment> getAppointmentHistory() {
        User currentUser = database.getCurrentUser();
        if (currentUser == null) {
            return List.of();
        }
        
        Date today = new Date();
        return database.getAppointmentsByPatientId(currentUser.getId()).stream()
            .filter(apt -> apt.getDate().before(today) || 
                          !apt.getStatus().equals(Constants.STATUS_CONFIRMED))
            .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
            .collect(Collectors.toList());
    }
    
    // Obtener todas las citas (admin)
    public List<Appointment> getAllAppointments() {
        if (!isAdminUser()) {
            System.out.println("Acceso denegado");
            return List.of();
        }
        
        return database.getAppointments();
    }
    
    // Métodos auxiliares privados
    private boolean isValidAppointmentTime(Schedule schedule, String time) {
        String startTime = schedule.getStartTime();
        String endTime = schedule.getEndTime();
        int duration = schedule.getDuration();
        
        // Convertir tiempos a minutos
        int startMinutes = timeToMinutes(startTime);
        int endMinutes = timeToMinutes(endTime);
        int appointmentMinutes = timeToMinutes(time);
        
        if (appointmentMinutes < startMinutes || appointmentMinutes >= endMinutes) {
            return false;
        }
        
        // Verificar que la hora sea múltiplo de la duración desde el inicio
        return (appointmentMinutes - startMinutes) % duration == 0;
    }
    
    private int timeToMinutes(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return hours * 60 + minutes;
    }
    
    private boolean hasExistingAppointment(Date date, String time, String doctorName) {
        return database.getAppointments().stream()
            .anyMatch(apt -> apt.getDate().equals(date) && 
                           apt.getTime().equals(time) && 
                           apt.getDoctorName().equals(doctorName) &&
                           apt.getStatus().equals(Constants.STATUS_CONFIRMED));
    }
    
    private boolean isAdminUser() {
        User currentUser = database.getCurrentUser();
        return currentUser != null && "admin".equals(currentUser.getRole());
    }
    
    // Generar slots de tiempo disponibles
    public List<String> generateAvailableTimeSlots(String scheduleId) {
        Schedule schedule = database.getScheduleById(scheduleId);
        if (schedule == null) {
            return List.of();
        }
        
        List<String> slots = new ArrayList<>();
        String startTime = schedule.getStartTime();
        String endTime = schedule.getEndTime();
        int duration = schedule.getDuration();
        
        int startMinutes = timeToMinutes(startTime);
        int endMinutes = timeToMinutes(endTime);
        
        for (int time = startMinutes; time < endMinutes; time += duration) {
            int hour = time / 60;
            int minute = time % 60;
            String timeSlot = String.format("%02d:%02d", hour, minute);
            
            // Verificar si el slot está disponible
            if (!hasExistingAppointment(schedule.getDate(), timeSlot, schedule.getDoctorName())) {
                slots.add(timeSlot);
            }
        }
        
        return slots;
    }
}