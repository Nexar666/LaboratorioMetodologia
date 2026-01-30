package citasmedicas.controller;

import citasmedicas.model.Schedule;
import citasmedicas.model.Database;
//import citasmedicas.util.Constants;
import citasmedicas.util.DateUtil;
import citasmedicas.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ScheduleController {
    private Database database;
    
    public ScheduleController() {
        this.database = Database.getInstance();
    }
    
    // Crear nuevo horario
    public boolean createSchedule(String doctorName, String specialty, Date date, 
                                 String startTime, String endTime, int duration, boolean available) {
        if (!isAdminUser()) {
            System.out.println("Solo administradores pueden crear horarios");
            return false;
        }
        
        // Validaciones
        if (doctorName == null || doctorName.trim().isEmpty()) {
            System.out.println("Nombre del médico requerido");
            return false;
        }
        
        if (specialty == null || specialty.trim().isEmpty()) {
            System.out.println("Especialidad requerida");
            return false;
        }
        
        if (date == null || DateUtil.isPastDate(date)) {
            System.out.println("Fecha inválida");
            return false;
        }
        
        if (!ValidationUtil.isValidTime(startTime) || !ValidationUtil.isValidTime(endTime)) {
            System.out.println("Horario inválido");
            return false;
        }
        
        if (!ValidationUtil.isValidTimeRange(startTime, endTime)) {
            System.out.println("El horario de fin debe ser posterior al de inicio");
            return false;
        }
        
        if (!ValidationUtil.isValidDuration(duration)) {
            System.out.println("Duración inválida. Debe estar entre 15 y 120 minutos y ser múltiplo de 5");
            return false;
        }
        
        // Crear el horario
        String id = database.generateScheduleId();
        Schedule schedule = new Schedule(
            id,
            doctorName,
            specialty,
            date,
            startTime,
            endTime,
            duration,
            available
        );
        
        return database.addSchedule(schedule);
    }
    
    // Actualizar horario
    public boolean updateSchedule(String id, String doctorName, String specialty, Date date, 
                                 String startTime, String endTime, int duration, boolean available) {
        if (!isAdminUser()) {
            System.out.println("Solo administradores pueden actualizar horarios");
            return false;
        }
        
        Schedule schedule = database.getScheduleById(id);
        if (schedule == null) {
            System.out.println("Horario no encontrado");
            return false;
        }
        
        // Validaciones (igual que crear)
        if (!ValidationUtil.isValidTimeRange(startTime, endTime)) {
            System.out.println("El horario de fin debe ser posterior al de inicio");
            return false;
        }
        
        if (!ValidationUtil.isValidDuration(duration)) {
            System.out.println("Duración inválida");
            return false;
        }
        
        // Actualizar
        schedule.setDoctorName(doctorName);
        schedule.setSpecialty(specialty);
        schedule.setDate(date);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setDuration(duration);
        schedule.setAvailable(available);
        
        return database.updateSchedule(schedule);
    }
    
    // Eliminar horario
    public boolean deleteSchedule(String id) {
        if (!isAdminUser()) {
            System.out.println("Solo administradores pueden eliminar horarios");
            return false;
        }
        
        return database.deleteSchedule(id);
    }
    
    // Obtener todos los horarios
    public List<Schedule> getAllSchedules() {
        return database.getSchedules();
    }
    
    // Obtener horarios por fecha
    public List<Schedule> getSchedulesByDate(Date date) {
        if (date == null) {
            return List.of();
        }
        return database.getSchedulesByDate(date);
    }
    
    // Obtener horarios por especialidad
    public List<Schedule> getSchedulesBySpecialty(String specialty) {
        if (specialty == null || specialty.trim().isEmpty()) {
            return List.of();
        }
        
        return database.getSchedules().stream()
            .filter(sch -> sch.getSpecialty().equalsIgnoreCase(specialty) && sch.isAvailable())
            .collect(java.util.stream.Collectors.toList());
    }
    
    // Obtener horarios por médico
    public List<Schedule> getSchedulesByDoctor(String doctorName) {
        if (doctorName == null || doctorName.trim().isEmpty()) {
            return List.of();
        }
        
        return database.getSchedules().stream()
            .filter(sch -> sch.getDoctorName().toLowerCase().contains(doctorName.toLowerCase()) && 
                          sch.isAvailable())
            .collect(java.util.stream.Collectors.toList());
    }
    
    // Verificar si el usuario actual es admin
    private boolean isAdminUser() {
        return database.getCurrentUser() != null && 
               "admin".equals(database.getCurrentUser().getRole());
    }
    
    // Generar slots de tiempo para un horario
    public List<String> generateTimeSlots(String scheduleId) {
        Schedule schedule = database.getScheduleById(scheduleId);
        if (schedule == null) {
            return List.of();
        }
        
        List<String> slots = new ArrayList<>();
        String startTime = schedule.getStartTime();
        String endTime = schedule.getEndTime();
        int duration = schedule.getDuration();
        
        String[] startParts = startTime.split(":");
        String[] endParts = endTime.split(":");
        
        int startHour = Integer.parseInt(startParts[0]);
        int startMin = Integer.parseInt(startParts[1]);
        int endHour = Integer.parseInt(endParts[0]);
        int endMin = Integer.parseInt(endParts[1]);
        
        int currentHour = startHour;
        int currentMin = startMin;
        
        while (currentHour < endHour || (currentHour == endHour && currentMin < endMin)) {
            String timeSlot = String.format("%02d:%02d", currentHour, currentMin);
            slots.add(timeSlot);
            
            currentMin += duration;
            if (currentMin >= 60) {
                currentHour += currentMin / 60;
                currentMin = currentMin % 60;
            }
        }
        
        return slots;
    }
}