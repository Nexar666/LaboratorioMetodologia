package citasmedicas.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CalendarComponent extends JDialog {
    private JPanel calendarPanel;
    private JLabel monthLabel;
    private Calendar calendar;
    private Date selectedDate;
    
    public CalendarComponent(JFrame parent) {
        super(parent, "Seleccionar Fecha", true);
        calendar = Calendar.getInstance();
        selectedDate = null;
        initComponents();
        setupCalendar();
    }
    
    // Agrega este constructor adicional para JDialog
    public CalendarComponent(JDialog parent) {
        super(parent, "Seleccionar Fecha", true);
        calendar = Calendar.getInstance();
        selectedDate = null;
        initComponents();
        setupCalendar();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Panel superior: mes y navegación
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(70, 130, 180));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 16));
        monthLabel.setForeground(Color.WHITE);
        
        JButton prevButton = new JButton("<");
        JButton nextButton = new JButton(">");
        
        prevButton.addActionListener(e -> {
            calendar.add(Calendar.MONTH, -1);
            setupCalendar();
        });
        
        nextButton.addActionListener(e -> {
            calendar.add(Calendar.MONTH, 1);
            setupCalendar();
        });
        
        topPanel.add(prevButton, BorderLayout.WEST);
        topPanel.add(monthLabel, BorderLayout.CENTER);
        topPanel.add(nextButton, BorderLayout.EAST);
        
        // Panel del calendario
        calendarPanel = new JPanel(new GridLayout(7, 7, 2, 2));
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel inferior: botones
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton selectButton = new JButton("Seleccionar");
        JButton cancelButton = new JButton("Cancelar");
        
        selectButton.addActionListener(e -> {
            selectedDate = calendar.getTime();
            dispose();
        });
        
        cancelButton.addActionListener(e -> {
            selectedDate = null;
            dispose();
        });
        
        bottomPanel.add(selectButton);
        bottomPanel.add(cancelButton);
        
        add(topPanel, BorderLayout.NORTH);
        add(calendarPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        setSize(400, 300);
        setLocationRelativeTo(getParent());
    }
    
    private void setupCalendar() {
        // Actualizar label del mes
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy");
        monthLabel.setText(monthFormat.format(calendar.getTime()));
        
        // Limpiar panel
        calendarPanel.removeAll();
        
        // Agregar días de la semana
        String[] days = {"Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb"};
        for (String day : days) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Arial", Font.BOLD, 12));
            dayLabel.setForeground(new Color(70, 130, 180));
            calendarPanel.add(dayLabel);
        }
        
        // Obtener primer día del mes
        Calendar temp = (Calendar) calendar.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = temp.get(Calendar.DAY_OF_WEEK);
        
        // Espacios en blanco para días antes del primer día
        for (int i = 1; i < firstDayOfWeek; i++) {
            calendarPanel.add(new JLabel(""));
        }
        
        // Días del mes
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        Calendar today = Calendar.getInstance();
        
        for (int day = 1; day <= daysInMonth; day++) {
            final int currentDay = day;
            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.setFont(new Font("Arial", Font.PLAIN, 12));
            
            // Verificar si es hoy
            boolean isToday = calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                             calendar.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                             day == today.get(Calendar.DAY_OF_MONTH);
            
            // Verificar si es fecha pasada
            Calendar dayCalendar = (Calendar) calendar.clone();
            dayCalendar.set(Calendar.DAY_OF_MONTH, day);
            boolean isPast = dayCalendar.before(today);
            
            if (isToday) {
                dayButton.setBackground(new Color(70, 130, 180));
                dayButton.setForeground(Color.WHITE);
            } else if (isPast) {
                dayButton.setBackground(Color.LIGHT_GRAY);
                dayButton.setForeground(Color.GRAY);
                dayButton.setEnabled(false);
            } else {
                dayButton.setBackground(Color.WHITE);
                dayButton.setForeground(Color.BLACK);
            }
            
            dayButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    calendar.set(Calendar.DAY_OF_MONTH, currentDay);
                    // Resetear selección anterior
                    for (Component comp : calendarPanel.getComponents()) {
                        if (comp instanceof JButton) {
                            JButton btn = (JButton) comp;
                            if (!btn.getText().isEmpty() && btn.isEnabled()) {
                                btn.setBackground(Color.WHITE);
                                btn.setForeground(Color.BLACK);
                            }
                        }
                    }
                    // Marcar selección actual
                    dayButton.setBackground(new Color(60, 179, 113));
                    dayButton.setForeground(Color.WHITE);
                }
            });
            
            calendarPanel.add(dayButton);
        }
        
        // Rellenar espacios restantes
        int totalCells = 42; // 6 semanas * 7 días
        int cellsUsed = firstDayOfWeek - 1 + daysInMonth;
        for (int i = cellsUsed; i < totalCells; i++) {
            calendarPanel.add(new JLabel(""));
        }
        
        calendarPanel.revalidate();
        calendarPanel.repaint();
    }
    
    public Date getSelectedDate() {
        return selectedDate;
    }
}