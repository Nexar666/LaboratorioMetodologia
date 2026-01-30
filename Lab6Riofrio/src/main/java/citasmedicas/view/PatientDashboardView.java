package citasmedicas.view;

import citasmedicas.controller.AuthController;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PatientDashboardView extends JFrame {
    private AuthController authController;
    
    public PatientDashboardView() {
        authController = new AuthController();
        initComponents();
        setupFrame();
    }
    
    private void initComponents() {
        setTitle("Panel del Paciente");
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Barra superior
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(60, 179, 113));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel lblWelcome = new JLabel("Bienvenido, Paciente");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        lblWelcome.setForeground(Color.WHITE);
        
        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.setBackground(new Color(220, 80, 80));
        btnLogout.setForeground(Color.WHITE);
        
        topPanel.add(lblWelcome, BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);
        
        // Panel de opciones
        JPanel optionsPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        JButton btnNewAppointment = new JButton("Agendar Nueva Cita");
        JButton btnViewHistory = new JButton("Ver Historial de Citas");
        JButton btnUpcomingAppointments = new JButton("Próximas Citas");
        
        Font buttonFont = new Font("Arial", Font.BOLD, 16);
        Dimension buttonSize = new Dimension(300, 80);
        
        btnNewAppointment.setFont(buttonFont);
        btnNewAppointment.setPreferredSize(buttonSize);
        btnNewAppointment.setBackground(new Color(60, 179, 113));
        btnNewAppointment.setForeground(Color.WHITE);
        
        btnViewHistory.setFont(buttonFont);
        btnViewHistory.setPreferredSize(buttonSize);
        btnViewHistory.setBackground(new Color(60, 179, 113));
        btnViewHistory.setForeground(Color.WHITE);
        
        btnUpcomingAppointments.setFont(buttonFont);
        btnUpcomingAppointments.setPreferredSize(buttonSize);
        btnUpcomingAppointments.setBackground(new Color(60, 179, 113));
        btnUpcomingAppointments.setForeground(Color.WHITE);
        
        optionsPanel.add(btnNewAppointment);
        optionsPanel.add(btnViewHistory);
        optionsPanel.add(btnUpcomingAppointments);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(optionsPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Event Listeners
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        
        btnNewAppointment.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(PatientDashboardView.this,
                    "Funcionalidad en desarrollo: Agendar Nueva Cita",
                    "Información",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        btnViewHistory.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(PatientDashboardView.this,
                    "Funcionalidad en desarrollo: Ver Historial de Citas",
                    "Información",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        btnUpcomingAppointments.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(PatientDashboardView.this,
                    "Funcionalidad en desarrollo: Próximas Citas",
                    "Información",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
    
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
    }
    
    private void logout() {
        authController.logout();
        LoginView loginView = new LoginView();
        loginView.setVisible(true);
        dispose();
    }
}