package citasmedicas.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[\\p{L} .'-]+$");
    private static final Pattern TIME_PATTERN = 
        Pattern.compile("^([01]?[0-9]|2[0-3]):[0-5][0-9]$");
    
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return name.length() >= 2 && NAME_PATTERN.matcher(name).matches();
    }
    
    public static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        return password.length() >= 6;
    }
    
    public static boolean isValidTime(String time) {
        if (time == null || time.trim().isEmpty()) {
            return false;
        }
        return TIME_PATTERN.matcher(time).matches();
    }
    
    public static boolean isValidTimeRange(String startTime, String endTime) {
        if (!isValidTime(startTime) || !isValidTime(endTime)) {
            return false;
        }
        
        String[] startParts = startTime.split(":");
        String[] endParts = endTime.split(":");
        
        int startHour = Integer.parseInt(startParts[0]);
        int startMin = Integer.parseInt(startParts[1]);
        int endHour = Integer.parseInt(endParts[0]);
        int endMin = Integer.parseInt(endParts[1]);
        
        if (endHour < startHour) {
            return false;
        }
        if (endHour == startHour && endMin <= startMin) {
            return false;
        }
        return true;
    }
    
    public static boolean isValidDuration(int duration) {
        return duration >= 15 && duration <= 120 && duration % 5 == 0;
    }
}