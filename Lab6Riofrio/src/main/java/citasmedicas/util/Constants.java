package citasmedicas.util;

public class Constants {
    // Roles de usuario
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_PATIENT = "patient";
    
    // Estados de cita
    public static final String STATUS_CONFIRMED = "confirmado";
    public static final String STATUS_CANCELLED = "cancelado";
    public static final String STATUS_COMPLETED = "completado";
    
    // Especialidades médicas - CORREGIDO: debe ser un array
    public static final String[] SPECIALTIES = {
        "Medicina General",
        "Cardiología",
        "Pediatría",
        "Dermatología",
        "Oftalmología",
        "Traumatología",
        "Ginecología",
        "Neurología",
        "Psiquiatría",
        "Odontología"
    };
    
    // Horarios de trabajo
    public static final int START_WORK_HOUR = 8;
    public static final int END_WORK_HOUR = 20;
    
    // Duración por defecto de citas
    public static final int DEFAULT_DURATION = 30;
    
    // Formato de fecha
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm";
    
    // Colores para consola (ANSI codes) - puedes eliminar estos si no usas consola
    public static final String RESET = "";
    public static final String BLACK = "";
    public static final String RED = "";
    public static final String GREEN = "";
    public static final String YELLOW = "";
    public static final String BLUE = "";
    public static final String PURPLE = "";
    public static final String CYAN = "";
    public static final String WHITE = "";
    
    public static final String BG_BLACK = "";
    public static final String BG_RED = "";
    public static final String BG_GREEN = "";
    public static final String BG_YELLOW = "";
    public static final String BG_BLUE = "";
    public static final String BG_PURPLE = "";
    public static final String BG_CYAN = "";
    public static final String BG_WHITE = "";
}