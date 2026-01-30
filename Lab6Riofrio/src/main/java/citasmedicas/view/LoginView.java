package citasmedicas.view;

import citasmedicas.controller.AuthController;
import citasmedicas.model.Database;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginView extends JFrame {
    private AuthController authController;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnRegister;
    
    public LoginView() {
        authController = new AuthController();
        initComponents();
        setupFrame();
    }
    
    private void initComponents() {
        setTitle("Sistema de Citas Médicas - Login");
        
        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        JLabel lblTitle = new JLabel("SISTEMA DE CITAS MÉDICAS");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        titlePanel.add(lblTitle);
        
        // Panel de formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Correo electrónico:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtEmail = new JTextField(20);
        formPanel.add(txtEmail, gbc);
        
        // Contraseña
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Contraseña:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtPassword = new JPasswordField(20);
        formPanel.add(txtPassword, gbc);
        
        // Botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setBackground(new Color(70, 130, 180));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setPreferredSize(new Dimension(150, 40));
        
        btnRegister = new JButton("Registrarse");
        btnRegister.setFont(new Font("Arial", Font.PLAIN, 14));
        btnRegister.setBackground(new Color(100, 100, 100));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setPreferredSize(new Dimension(150, 40));
        
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnRegister);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        formPanel.add(buttonPanel, gbc);
        
        // Credenciales de prueba
        JPanel testPanel = new JPanel();
        testPanel.setBackground(new Color(255, 255, 200));
        testPanel.setBorder(BorderFactory.createTitledBorder("Credenciales de prueba"));
        testPanel.setLayout(new BoxLayout(testPanel, BoxLayout.Y_AXIS));
        
        JLabel lblTest1 = new JLabel("Paciente: paciente@mail.com / 123456");
        JLabel lblTest2 = new JLabel("Admin: admin@mail.com / admin123");
        lblTest1.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTest2.setFont(new Font("Arial", Font.PLAIN, 12));
        
        testPanel.add(lblTest1);
        testPanel.add(lblTest2);
        
        // Agregar componentes al panel principal
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(testPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Event Listeners
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterView();
            }
        });
        
        // Enter key para login
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
    }
    
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null); // Centrar ventana
        setResizable(false);
    }
    
    private void login() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor complete todos los campos", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (authController.login(email, password)) {
            JOptionPane.showMessageDialog(this, 
                "Inicio de sesión exitoso", 
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Abrir Dashboard según el rol
            openDashboard();
            dispose(); // Cerrar ventana de login
        } else {
            JOptionPane.showMessageDialog(this, 
                "Credenciales incorrectas", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtEmail.requestFocus();
        }
    }
    
    private void openDashboard() {
        // Verificar si es admin o paciente
        if (authController.isAdmin()) {
            // Abrir dashboard de administrador
            AdminDashboardView adminView = new AdminDashboardView();
            adminView.setVisible(true);
        } else {
            // Abrir dashboard de paciente
            PatientDashboardView patientView = new PatientDashboardView();
            patientView.setVisible(true);
        }
    }
    
    private void openRegisterView() {
        RegisterView registerView = new RegisterView();
        registerView.setVisible(true);
        dispose();
    }
}