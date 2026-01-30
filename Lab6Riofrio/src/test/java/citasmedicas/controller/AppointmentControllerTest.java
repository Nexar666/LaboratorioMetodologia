package citasmedicas.controller;

import citasmedicas.model.Appointment;
import citasmedicas.model.Database;
import citasmedicas.model.Schedule;
import citasmedicas.model.User;
import citasmedicas.util.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentControllerTest {
    
    private AppointmentController appointmentController;
    private Database database;
    private SimpleDateFormat dateFormat;
    
    @BeforeEach
    void setUp() {
        // Resetear base de datos
        database = Database.getInstance();
        database.logout();
        
        appointmentController = new AppointmentController();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }
    
    @Test
    @DisplayName("Crear cita exitosa como paciente")
    void testCrearCitaExitosa() {
        // Arrange - Login como paciente
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        Schedule schedule = database.getSchedules().get(0); // Tomamos el primer horario disponible
        String scheduleId = schedule.getId();
        String time = "09:00"; // Hora válida para el horario
        String reason = "Control rutinario";
        
        // Verificar que el horario esté disponible
        assertTrue(schedule.isAvailable(), "El horario debería estar disponible");
        
        // Act
        boolean resultado = appointmentController.createAppointment(scheduleId, time, reason);
        
        // Assert
        assertTrue(resultado, "La creación de cita debería ser exitosa");
        
        // Verificar que la cita se creó
        List<Appointment> citas = appointmentController.getUserAppointments();
        assertFalse(citas.isEmpty(), "Debería haber al menos una cita");
        
        Appointment citaCreada = citas.get(citas.size() - 1); // Última cita creada
        assertEquals(Constants.STATUS_CONFIRMED, citaCreada.getStatus(), "La cita debería estar confirmada");
        assertEquals(reason, citaCreada.getReason(), "El motivo debería coincidir");
    }
    
    @Test
    @DisplayName("Crear cita fallida - Usuario no es paciente")
    void testCrearCitaNoPaciente() {
        // Arrange - Login como admin (no puede crear citas)
        database.setCurrentUser(new User("U1", "Admin", "admin@mail.com", "admin123", "admin"));
        
        Schedule schedule = database.getSchedules().get(0);
        String scheduleId = schedule.getId();
        String time = "09:00";
        String reason = "Control";
        
        // Act
        boolean resultado = appointmentController.createAppointment(scheduleId, time, reason);
        
        // Assert
        assertFalse(resultado, "No debería permitir crear cita si no es paciente");
    }
    
    @Test
    @DisplayName("Crear cita fallida - Horario no disponible")
    void testCrearCitaHorarioNoDisponible() {
        // Arrange - Login como paciente
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        Schedule schedule = database.getSchedules().get(0);
        schedule.setAvailable(false); // Hacemos el horario no disponible
        String scheduleId = schedule.getId();
        String time = "09:00";
        String reason = "Control";
        
        // Act
        boolean resultado = appointmentController.createAppointment(scheduleId, time, reason);
        
        // Assert
        assertFalse(resultado, "No debería permitir crear cita en horario no disponible");
    }
    
    @Test
    @DisplayName("Crear cita fallida - Hora no válida para el horario")
    void testCrearCitaHoraInvalida() {
        // Arrange - Login como paciente
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        Schedule schedule = database.getSchedules().get(0);
        String scheduleId = schedule.getId();
        String time = "07:00"; // Hora fuera del rango del horario
        String reason = "Control";
        
        // Act
        boolean resultado = appointmentController.createAppointment(scheduleId, time, reason);
        
        // Assert
        assertFalse(resultado, "No debería permitir crear cita con hora inválida");
    }
    
    @Test
    @DisplayName("Cancelar cita exitosa - Paciente cancela su propia cita")
    void testCancelarCitaExitosa() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        // Primero creamos una cita
        Schedule schedule = database.getSchedules().get(0);
        String appointmentId = "A1"; // Cita existente del paciente
        
        // Act
        boolean resultado = appointmentController.cancelAppointment(appointmentId);
        
        // Assert
        assertTrue(resultado, "La cancelación debería ser exitosa");
        
        // Verificar que la cita esté cancelada
        Appointment citaCancelada = database.getAppointmentById(appointmentId);
        assertEquals(Constants.STATUS_CANCELLED, citaCancelada.getStatus(), "La cita debería estar cancelada");
    }
    
    @Test
    @DisplayName("Cancelar cita fallida - Sin permisos")
    void testCancelarCitaSinPermisos() {
        // Arrange - Login como paciente diferente
        database.setCurrentUser(new User("U3", "María González", "maria@mail.com", "123456", "patient"));
        
        String appointmentId = "A1"; // Cita de Juan Pérez
        
        // Act
        boolean resultado = appointmentController.cancelAppointment(appointmentId);
        
        // Assert
        assertFalse(resultado, "No debería permitir cancelar cita de otro paciente");
    }
    
    @Test
    @DisplayName("Cancelar cita exitosa - Admin cancela cualquier cita")
    void testCancelarCitaAdmin() {
        // Arrange - Login como admin
        database.setCurrentUser(new User("U1", "Admin", "admin@mail.com", "admin123", "admin"));
        
        String appointmentId = "A1";
        
        // Act
        boolean resultado = appointmentController.cancelAppointment(appointmentId);
        
        // Assert
        assertTrue(resultado, "Admin debería poder cancelar cualquier cita");
    }
    
    @Test
    @DisplayName("Reprogramar cita exitosa")
    void testReprogramarCitaExitosa() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        String appointmentId = "A1";
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 5); // Fecha futura
        Date nuevaFecha = cal.getTime();
        String nuevaHora = "10:00";
        
        // Act
        boolean resultado = appointmentController.rescheduleAppointment(appointmentId, nuevaFecha, nuevaHora);
        
        // Assert
        assertTrue(resultado, "La reprogramación debería ser exitosa");
        
        Appointment citaReprogramada = database.getAppointmentById(appointmentId);
        assertEquals(nuevaFecha, citaReprogramada.getDate(), "La fecha debería actualizarse");
        assertEquals(nuevaHora, citaReprogramada.getTime(), "La hora debería actualizarse");
    }
    
    @Test
    @DisplayName("Reprogramar cita fallida - Fecha pasada")
    void testReprogramarCitaFechaPasada() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        String appointmentId = "A1";
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -5); // Fecha pasada
        Date fechaPasada = cal.getTime();
        String nuevaHora = "10:00";
        
        // Act
        boolean resultado = appointmentController.rescheduleAppointment(appointmentId, fechaPasada, nuevaHora);
        
        // Assert
        assertFalse(resultado, "No debería permitir reprogramar a fecha pasada");
    }
    
    @Test
    @DisplayName("Completar cita exitosa - Admin")
    void testCompletarCitaAdmin() {
        // Arrange - Login como admin
        database.setCurrentUser(new User("U1", "Admin", "admin@mail.com", "admin123", "admin"));
        
        String appointmentId = "A1";
        
        // Act
        boolean resultado = appointmentController.completeAppointment(appointmentId);
        
        // Assert
        assertTrue(resultado, "Admin debería poder completar la cita");
        
        Appointment citaCompletada = database.getAppointmentById(appointmentId);
        assertEquals(Constants.STATUS_COMPLETED, citaCompletada.getStatus(), "La cita debería estar completada");
    }
    
    @Test
    @DisplayName("Completar cita fallida - No admin")
    void testCompletarCitaNoAdmin() {
        // Arrange - Login como paciente
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        String appointmentId = "A1";
        
        // Act
        boolean resultado = appointmentController.completeAppointment(appointmentId);
        
        // Assert
        assertFalse(resultado, "Solo admin debería poder completar citas");
    }
    
    @Test
    @DisplayName("Obtener citas del usuario")
    void testGetUserAppointments() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        // Act
        List<Appointment> citas = appointmentController.getUserAppointments();
        
        // Assert
        assertNotNull(citas, "La lista no debería ser null");
        assertTrue(citas.size() > 0, "Debería tener al menos una cita");
        
        // Verificar que todas las citas sean del usuario actual
        for (Appointment cita : citas) {
            assertEquals("U2", cita.getPatientId(), "Todas las citas deberían ser del usuario U2");
        }
    }
    
    @Test
    @DisplayName("Obtener próximas citas")
    void testGetUpcomingAppointments() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        // Act
        List<Appointment> proximasCitas = appointmentController.getUpcomingAppointments();
        
        // Assert
        assertNotNull(proximasCitas, "La lista no debería ser null");
        
        // Verificar que todas las citas estén confirmadas y no sean pasadas
        Date hoy = new Date();
        for (Appointment cita : proximasCitas) {
            assertEquals(Constants.STATUS_CONFIRMED, cita.getStatus(), "Todas deberían estar confirmadas");
            assertFalse(cita.getDate().before(hoy), "Ninguna debería ser fecha pasada");
        }
    }
    
    @Test
    @DisplayName("Obtener historial de citas")
    void testGetAppointmentHistory() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        // Act
        List<Appointment> historial = appointmentController.getAppointmentHistory();
        
        // Assert
        assertNotNull(historial, "La lista no debería ser null");
        
        // Verificar que sean citas pasadas o no confirmadas
        Date hoy = new Date();
        for (Appointment cita : historial) {
            boolean esPasada = cita.getDate().before(hoy);
            boolean noConfirmada = !cita.getStatus().equals(Constants.STATUS_CONFIRMED);
            assertTrue(esPasada || noConfirmada, "Debería ser fecha pasada o no confirmada");
        }
    }
    
    @Test
    @DisplayName("Obtener todas las citas - Admin")
    void testGetAllAppointmentsAdmin() {
        // Arrange - Login como admin
        database.setCurrentUser(new User("U1", "Admin", "admin@mail.com", "admin123", "admin"));
        
        // Act
        List<Appointment> todasCitas = appointmentController.getAllAppointments();
        
        // Assert
        assertNotNull(todasCitas, "La lista no debería ser null");
        assertTrue(todasCitas.size() > 0, "Debería haber citas en la base de datos");
    }
    
    @Test
    @DisplayName("Obtener todas las citas - No admin")
    void testGetAllAppointmentsNoAdmin() {
        // Arrange - Login como paciente
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        // Act
        List<Appointment> citas = appointmentController.getAllAppointments();
        
        // Assert
        assertNotNull(citas, "La lista no debería ser null");
        assertTrue(citas.isEmpty(), "Paciente no debería ver todas las citas");
    }
    
    @Test
    @DisplayName("Generar slots de tiempo disponibles")
    void testGenerateAvailableTimeSlots() {
        // Arrange
        database.setCurrentUser(new User("U2", "Juan Pérez", "paciente@mail.com", "123456", "patient"));
        
        Schedule schedule = database.getSchedules().get(0);
        String scheduleId = schedule.getId();
        
        // Act
        List<String> slots = appointmentController.generateAvailableTimeSlots(scheduleId);
        
        // Assert
        assertNotNull(slots, "La lista no debería ser null");
        assertFalse(slots.isEmpty(), "Debería haber slots disponibles");
        
        // Verificar formato de los slots
        for (String slot : slots) {
            assertTrue(slot.matches("^([01]?[0-9]|2[0-3]):[0-5][0-9]$"), 
                      "El slot debería tener formato HH:MM: " + slot);
        }
    }
    
    @Test
    @DisplayName("Generar slots vacíos - Horario no encontrado")
    void testGenerateAvailableTimeSlotsHorarioNoEncontrado() {
        // Arrange
        String scheduleId = "ID_INEXISTENTE";
        
        // Act
        List<String> slots = appointmentController.generateAvailableTimeSlots(scheduleId);
        
        // Assert
        assertNotNull(slots, "La lista no debería ser null");
        assertTrue(slots.isEmpty(), "Debería retornar lista vacía para horario no encontrado");
    }
}