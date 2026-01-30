package citasmedicas.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtil {
    private static final SimpleDateFormat fechaCompleta = 
        new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
    private static final SimpleDateFormat fechaCorta = 
        new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat horaFormato = 
        new SimpleDateFormat("HH:mm");
    
    public static String formatDateComplete(Date date) {
        if (date == null) return "";
        return fechaCompleta.format(date);
    }
    
    public static String formatDateShort(Date date) {
        if (date == null) return "";
        return fechaCorta.format(date);
    }
    
    public static String formatTime(Date date) {
        if (date == null) return "";
        return horaFormato.format(date);
    }
    
    public static String formatTime(String time) {
        return time; // Ya debería estar en formato HH:mm
    }
    
    public static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return cal.getTime();
    }
    
    public static boolean isPastDate(Date date) {
        Date today = new Date();
        return date.before(today);
    }
    
    public static boolean isToday(Date date) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(new Date());
        cal2.setTime(date);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
               cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }
}