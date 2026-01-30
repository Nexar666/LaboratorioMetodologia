package citasmedicas.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminDashboardView extends JFrame {
    
    public AdminDashboardView() {
        initComponents();
        setupFrame();
    }
    
    private void initComponents() {
        setTitle("Panel de Administración - Sistema de Citas Médicas");
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // ========== BARRA SUPERIOR ==========
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(70, 130, 180));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        JLabel lblWelcome = new JLabel("Panel de Administración");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 22));
        lblWelcome.setForeground(Color.WHITE);
        
        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 12));
        btnLogout.setBackground(new Color(220, 80, 80));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        topPanel.add(lblWelcome, BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);
        
        // ========== PANEL DE OPCIONES ==========
        JPanel optionsPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        optionsPanel.setBackground(new Color(240, 240, 240));
        
        JButton btnManageSchedules = createMenuButton("Gestionar Horarios Médicos", 
            "Administrar horarios disponibles del personal médico", 
            new Color(60, 179, 113));
        
        JButton btnManageUsers = createMenuButton("Gestionar Usuarios", 
            "Administrar usuarios del sistema", 
            new Color(100, 149, 237));
        
        JButton btnViewAllAppointments = createMenuButton("Ver Todas las Citas", 
            "Visualizar y administrar todas las citas del sistema", 
            new Color(255, 140, 0));
        
        optionsPanel.add(btnManageSchedules);
        optionsPanel.add(btnManageUsers);
        optionsPanel.add(btnViewAllAppointments);
        
        // ========== PANEL DE INFORMACIÓN ==========
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        infoPanel.setBackground(new Color(245, 245, 245));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Información del Sistema"));
        
        JLabel lblInfo = new JLabel("Sistema de Citas Médicas v1.0 - Modo Administrador");
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblInfo.setForeground(new Color(100, 100, 100));
        infoPanel.add(lblInfo);
        
        // ========== ENSAMBLAR TODO ==========
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(optionsPanel, BorderLayout.CENTER);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // ========== EVENT LISTENERS ==========
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        
        btnManageSchedules.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openScheduleManagement();
            }
        });
        
        btnManageUsers.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openUserManagement();
            }
        });
        
        btnViewAllAppointments.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAllAppointments();
            }
        });
    }
    
    private JButton createMenuButton(String title, String tooltip, Color color) {
        JButton button = new JButton("<html><center><b>" + title + "</b><br>" +
                                    "<font size='2' color='#666666'>" + 
                                    tooltip + "</font></center></html>");
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);
        
        // Efecto hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void openScheduleManagement() {
        // Abrir directamente ScheduleView SIN mensaje de desarrollo
        ScheduleView scheduleView = new ScheduleView();
        scheduleView.setVisible(true);
        dispose(); // Cerrar esta ventana
    }
    
    private void openUserManagement() {
        // Muestra mensaje solo para esta funcionalidad (si está en desarrollo)
        JOptionPane.showMessageDialog(this,
            "Funcionalidad en desarrollo: Gestionar Usuarios\nPróximamente disponible",
            "Información",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void openAllAppointments() {
        // Muestra mensaje solo para esta funcionalidad (si está en desarrollo)
        JOptionPane.showMessageDialog(this,
            "Funcionalidad en desarrollo: Ver Todas las Citas\nPróximamente disponible",
            "Información",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea cerrar sesión?",
            "Confirmar Cierre de Sesión",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            LoginView loginView = new LoginView();
            loginView.setVisible(true);
            dispose();
        }
    }
}