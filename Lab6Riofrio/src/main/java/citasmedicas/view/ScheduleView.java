package citasmedicas.view;

import citasmedicas.controller.ScheduleController;
import citasmedicas.model.Schedule;
import citasmedicas.util.Constants;
import citasmedicas.view.components.CalendarComponent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ScheduleView extends JFrame {
    private ScheduleController scheduleController;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnBack;
    private JTextField txtSearch;
    private JComboBox<String> cmbSpecialtyFilter;
    
    public ScheduleView() {
        scheduleController = new ScheduleController();
        initComponents();
        setupFrame();
        loadSchedules();
    }
    
    private void initComponents() {
        setTitle("Gestión de Horarios Médicos - CRUD Completo");
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ========== PANEL SUPERIOR ==========
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        JLabel lblTitle = new JLabel("GESTIÓN DE HORARIOS MÉDICOS");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(70, 130, 180));
        
        // Panel de búsqueda y filtros
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.add(new JLabel("Buscar:"));
        txtSearch = new JTextField(15);
        filterPanel.add(txtSearch);
        
        filterPanel.add(new JLabel("Especialidad:"));
        cmbSpecialtyFilter = new JComboBox<>(Constants.SPECIALTIES);
        cmbSpecialtyFilter.insertItemAt("Todas", 0);
        cmbSpecialtyFilter.setSelectedIndex(0);
        filterPanel.add(cmbSpecialtyFilter);
        
        JButton btnSearch = new JButton("Buscar");
        btnSearch.setBackground(new Color(100, 149, 237));
        btnSearch.setForeground(Color.WHITE);
        filterPanel.add(btnSearch);
        
        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);
        
        // ========== PANEL CENTRAL - TABLA ==========
        String[] columnNames = {"ID", "Médico", "Especialidad", "Fecha", "Hora Inicio", 
                                "Hora Fin", "Duración (min)", "Disponible"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 7) { // Columna "Disponible"
                    return Boolean.class;
                }
                return String.class;
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(70, 130, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Agregar tooltips a la tabla
        table.setToolTipText("Seleccione un horario para editarlo o eliminarlo");
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Lista de Horarios Médicos"));
        
        // ========== PANEL INFERIOR - BOTONES ==========
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        btnAdd = createStyledButton("Agregar Nuevo", new Color(60, 179, 113), "Agregar un nuevo horario médico");
        btnEdit = createStyledButton("Editar", new Color(255, 140, 0), "Editar horario seleccionado");
        btnDelete = createStyledButton("Eliminar", new Color(220, 80, 80), "Eliminar horario seleccionado");
        btnRefresh = createStyledButton("Actualizar", new Color(100, 149, 237), "Actualizar lista de horarios");
        btnBack = createStyledButton("Volver", new Color(150, 150, 150), "Volver al dashboard");
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnBack);
        
        // ========== PANEL DE INFORMACIÓN ==========
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(240, 240, 240));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Información"));
        
        JLabel lblInfo = new JLabel("Total de horarios: 0");
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        infoPanel.add(lblInfo);
        
        // ========== ENSAMBLAR TODO ==========
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // ========== EVENT LISTENERS ==========
        btnAdd.addActionListener(e -> showAddDialog());
        btnEdit.addActionListener(e -> editSchedule());
        btnDelete.addActionListener(e -> deleteSchedule());
        btnRefresh.addActionListener(e -> loadSchedules());
        btnBack.addActionListener(e -> goBack());
        btnSearch.addActionListener(e -> searchSchedules());
        
        // Doble click en tabla para editar
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editSchedule();
                }
            }
        });
        
        // Buscar al presionar Enter
        txtSearch.addActionListener(e -> searchSchedules());
        
        // Filtrar al cambiar especialidad
        cmbSpecialtyFilter.addActionListener(e -> filterBySpecialty());
    }
    
    private JButton createStyledButton(String text, Color color, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(140, 40));
        button.setFocusPainted(false);
        button.setToolTipText(tooltip);
        return button;
    }
    
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }
    
    private void loadSchedules() {
        // Limpiar tabla
        tableModel.setRowCount(0);
        
        // Obtener todos los horarios
        List<Schedule> schedules = scheduleController.getAllSchedules();
        
        // Formateador de fecha
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        // Agregar filas a la tabla
        for (Schedule schedule : schedules) {
            Object[] row = {
                schedule.getId(),
                schedule.getDoctorName(),
                schedule.getSpecialty(),
                dateFormat.format(schedule.getDate()),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getDuration(),
                schedule.isAvailable()
            };
            tableModel.addRow(row);
        }
        
        // Actualizar contador
        updateInfoLabel(schedules.size());
        
        JOptionPane.showMessageDialog(this, 
            "Cargados " + schedules.size() + " horarios médicos", 
            "Información", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void updateInfoLabel(int count) {
        // Buscar y actualizar el label de información
        Component[] components = ((JPanel)((JPanel)getContentPane().getComponent(0)).getComponent(3)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JLabel) {
                ((JLabel) comp).setText("Total de horarios: " + count);
                break;
            }
        }
    }
    
    private void showAddDialog() {
        JDialog dialog = new JDialog(this, "Agregar Nuevo Horario Médico", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Campos del formulario
        JTextField txtDoctorName = new JTextField(20);
        JComboBox<String> cmbSpecialty = new JComboBox<>(Constants.SPECIALTIES);
        JTextField txtDate = new JTextField(15);
        JButton btnDatePicker = new JButton("Calendario");
        JTextField txtStartTime = new JTextField(10);
        JTextField txtEndTime = new JTextField(10);
        JSpinner spnDuration = new JSpinner(new SpinnerNumberModel(30, 15, 120, 5));
        JCheckBox chkAvailable = new JCheckBox("", true);
        
        // Configurar placeholders
        txtDate.setText("dd/mm/aaaa");
        txtStartTime.setText("HH:MM");
        txtEndTime.setText("HH:MM");
        
        // Agregar campos al formulario
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nombre del Médico:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDoctorName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Especialidad:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(cmbSpecialty, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Fecha:*"), gbc);
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.add(txtDate);
        datePanel.add(btnDatePicker);
        gbc.gridx = 1;
        formPanel.add(datePanel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Hora Inicio:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtStartTime, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Hora Fin:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtEndTime, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Duración (min):*"), gbc);
        gbc.gridx = 1;
        formPanel.add(spnDuration, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Disponible:"), gbc);
        gbc.gridx = 1;
        formPanel.add(chkAvailable, gbc);
        
        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnSave = createStyledButton("Guardar", new Color(60, 179, 113), "");
        JButton btnCancel = createStyledButton("Cancelar", new Color(150, 150, 150), "");
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Event Listeners para el diálogo
        btnDatePicker.addActionListener(e -> {
            CalendarComponent calendarDialog = new CalendarComponent(dialog);
            calendarDialog.setVisible(true);
            Date selectedDate = calendarDialog.getSelectedDate();
            if (selectedDate != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                txtDate.setText(sdf.format(selectedDate));
            }
        });
        
        btnSave.addActionListener(e -> {
            try {
                // Validar campos obligatorios
                String doctorName = txtDoctorName.getText().trim();
                if (doctorName.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, 
                        "El nombre del médico es obligatorio", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String specialty = (String) cmbSpecialty.getSelectedItem();
                String dateStr = txtDate.getText().trim();
                String startTime = txtStartTime.getText().trim();
                String endTime = txtEndTime.getText().trim();
                int duration = (int) spnDuration.getValue();
                boolean available = chkAvailable.isSelected();
                
                // Validar formato de fecha
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                Date date;
                try {
                    date = sdf.parse(dateStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Formato de fecha inválido. Use dd/mm/aaaa", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validar que la fecha no sea pasada
                if (date.before(new Date())) {
                    JOptionPane.showMessageDialog(dialog, 
                        "No se pueden crear horarios en fechas pasadas", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validar formato de hora
                if (!startTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$") ||
                    !endTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Formato de hora inválido. Use HH:MM (24h)", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validar que hora fin sea mayor que hora inicio
                String[] startParts = startTime.split(":");
                String[] endParts = endTime.split(":");
                int startHour = Integer.parseInt(startParts[0]);
                int startMin = Integer.parseInt(startParts[1]);
                int endHour = Integer.parseInt(endParts[0]);
                int endMin = Integer.parseInt(endParts[1]);
                
                if (endHour < startHour || (endHour == startHour && endMin <= startMin)) {
                    JOptionPane.showMessageDialog(dialog, 
                        "La hora de fin debe ser posterior a la hora de inicio", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Crear horario
                boolean success = scheduleController.createSchedule(
                    doctorName, specialty, date, startTime, endTime, duration, available);
                
                if (success) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Horario creado exitosamente", 
                        "Éxito", 
                        JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadSchedules();
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                        "Error al crear el horario", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void editSchedule() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Por favor seleccione un horario para editar", 
                "Advertencia", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String scheduleId = (String) tableModel.getValueAt(selectedRow, 0);
        Schedule schedule = scheduleController.getAllSchedules().stream()
            .filter(s -> s.getId().equals(scheduleId))
            .findFirst()
            .orElse(null);
        
        if (schedule == null) {
            JOptionPane.showMessageDialog(this, 
                "Horario no encontrado", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "Editar Horario Médico", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Campos del formulario con datos actuales
        JTextField txtDoctorName = new JTextField(schedule.getDoctorName(), 20);
        JComboBox<String> cmbSpecialty = new JComboBox<>(Constants.SPECIALTIES);
        cmbSpecialty.setSelectedItem(schedule.getSpecialty());
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        JTextField txtDate = new JTextField(dateFormat.format(schedule.getDate()), 15);
        JButton btnDatePicker = new JButton("Calendario");
        
        JTextField txtStartTime = new JTextField(schedule.getStartTime(), 10);
        JTextField txtEndTime = new JTextField(schedule.getEndTime(), 10);
        JSpinner spnDuration = new JSpinner(new SpinnerNumberModel(schedule.getDuration(), 15, 120, 5));
        JCheckBox chkAvailable = new JCheckBox("", schedule.isAvailable());
        
        // Agregar campos al formulario (igual que en agregar)
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nombre del Médico:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDoctorName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Especialidad:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(cmbSpecialty, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Fecha:*"), gbc);
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.add(txtDate);
        datePanel.add(btnDatePicker);
        gbc.gridx = 1;
        formPanel.add(datePanel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Hora Inicio:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtStartTime, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Hora Fin:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtEndTime, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Duración (min):*"), gbc);
        gbc.gridx = 1;
        formPanel.add(spnDuration, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Disponible:"), gbc);
        gbc.gridx = 1;
        formPanel.add(chkAvailable, gbc);
        
        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnUpdate = createStyledButton("Actualizar", new Color(60, 179, 113), "");
        JButton btnCancel = createStyledButton("Cancelar", new Color(150, 150, 150), "");
        
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnCancel);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Event Listeners
        btnDatePicker.addActionListener(e -> {
            CalendarComponent calendarDialog = new CalendarComponent(dialog);
            calendarDialog.setVisible(true);
            Date selectedDate = calendarDialog.getSelectedDate();
            if (selectedDate != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                txtDate.setText(sdf.format(selectedDate));
            }
        });
        
        btnUpdate.addActionListener(e -> {
            try {
                // Validaciones (igual que en agregar)
                String doctorName = txtDoctorName.getText().trim();
                if (doctorName.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, 
                        "El nombre del médico es obligatorio", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String specialty = (String) cmbSpecialty.getSelectedItem();
                String dateStr = txtDate.getText().trim();
                String startTime = txtStartTime.getText().trim();
                String endTime = txtEndTime.getText().trim();
                int duration = (int) spnDuration.getValue();
                boolean available = chkAvailable.isSelected();
                
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                Date date;
                try {
                    date = sdf.parse(dateStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Formato de fecha inválido. Use dd/mm/aaaa", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validar formato de hora
                if (!startTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$") ||
                    !endTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Formato de hora inválido. Use HH:MM (24h)", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validar que hora fin sea mayor que hora inicio
                String[] startParts = startTime.split(":");
                String[] endParts = endTime.split(":");
                int startHour = Integer.parseInt(startParts[0]);
                int startMin = Integer.parseInt(startParts[1]);
                int endHour = Integer.parseInt(endParts[0]);
                int endMin = Integer.parseInt(endParts[1]);
                
                if (endHour < startHour || (endHour == startHour && endMin <= startMin)) {
                    JOptionPane.showMessageDialog(dialog, 
                        "La hora de fin debe ser posterior a la hora de inicio", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Actualizar horario
                boolean success = scheduleController.updateSchedule(
                    scheduleId, doctorName, specialty, date, startTime, endTime, duration, available);
                
                if (success) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Horario actualizado exitosamente", 
                        "Éxito", 
                        JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadSchedules();
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                        "Error al actualizar el horario", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void deleteSchedule() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Por favor seleccione un horario para eliminar", 
                "Advertencia", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String scheduleId = (String) tableModel.getValueAt(selectedRow, 0);
        String doctorName = (String) tableModel.getValueAt(selectedRow, 1);
        String specialty = (String) tableModel.getValueAt(selectedRow, 2);
        String date = (String) tableModel.getValueAt(selectedRow, 3);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "<html><b>¿Está seguro de eliminar este horario?</b><br><br>" +
            "Médico: " + doctorName + "<br>" +
            "Especialidad: " + specialty + "<br>" +
            "Fecha: " + date + "</html>", 
            "Confirmar Eliminación", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = scheduleController.deleteSchedule(scheduleId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Horario eliminado exitosamente", 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadSchedules();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error al eliminar el horario", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void searchSchedules() {
        String searchText = txtSearch.getText().trim().toLowerCase();
        
        if (searchText.isEmpty()) {
            loadSchedules();
            return;
        }
        
        // Filtrar horarios
        List<Schedule> allSchedules = scheduleController.getAllSchedules();
        tableModel.setRowCount(0);
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        int count = 0;
        for (Schedule schedule : allSchedules) {
            if (schedule.getDoctorName().toLowerCase().contains(searchText) ||
                schedule.getSpecialty().toLowerCase().contains(searchText) ||
                schedule.getId().toLowerCase().contains(searchText) ||
                schedule.getStartTime().toLowerCase().contains(searchText) ||
                schedule.getEndTime().toLowerCase().contains(searchText)) {
                
                Object[] row = {
                    schedule.getId(),
                    schedule.getDoctorName(),
                    schedule.getSpecialty(),
                    dateFormat.format(schedule.getDate()),
                    schedule.getStartTime(),
                    schedule.getEndTime(),
                    schedule.getDuration(),
                    schedule.isAvailable()
                };
                tableModel.addRow(row);
                count++;
            }
        }
        
        updateInfoLabel(count);
        
        JOptionPane.showMessageDialog(this, 
            "Encontrados " + count + " resultados para: \"" + searchText + "\"", 
            "Búsqueda", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void filterBySpecialty() {
        String selectedSpecialty = (String) cmbSpecialtyFilter.getSelectedItem();
        
        if (selectedSpecialty == null || selectedSpecialty.equals("Todas")) {
            loadSchedules();
            return;
        }
        
        List<Schedule> allSchedules = scheduleController.getAllSchedules();
        tableModel.setRowCount(0);
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        int count = 0;
        for (Schedule schedule : allSchedules) {
            if (schedule.getSpecialty().equals(selectedSpecialty)) {
                Object[] row = {
                    schedule.getId(),
                    schedule.getDoctorName(),
                    schedule.getSpecialty(),
                    dateFormat.format(schedule.getDate()),
                    schedule.getStartTime(),
                    schedule.getEndTime(),
                    schedule.getDuration(),
                    schedule.isAvailable()
                };
                tableModel.addRow(row);
                count++;
            }
        }
        
        updateInfoLabel(count);
        
        JOptionPane.showMessageDialog(this, 
            "Mostrando " + count + " horarios de " + selectedSpecialty, 
            "Filtro", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void goBack() {
        AdminDashboardView adminView = new AdminDashboardView();
        adminView.setVisible(true);
        dispose();
    }
}