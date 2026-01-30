package citasmedicas.view;

import citasmedicas.controller.AuthController;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterView extends JFrame {
    private AuthController authController;
    private JTextField txtNombre, txtEmail;
    private JPasswordField txtPassword, txtConfirmPassword;
    private JButton btnRegister, btnBack;
    
    public RegisterView() {
        authController = new AuthController();
        initComponents();
        setupFrame();
    }
    
    private void initComponents() {
        setTitle("Registro de Usuario");
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Título
        JLabel lblTitle = new JLabel("REGISTRO DE USUARIO", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(70, 130, 180));
        
        // Panel de formulario
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        formPanel.add(new JLabel("Nombre completo:"));
        txtNombre = new JTextField();
        formPanel.add(txtNombre);
        
        formPanel.add(new JLabel("Correo electrónico:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);
        
        formPanel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        formPanel.add(txtPassword);
        
        formPanel.add(new JLabel("Confirmar contraseña:"));
        txtConfirmPassword = new JPasswordField();
        formPanel.add(txtConfirmPassword);
        
        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnRegister = new JButton("Registrarse");
        btnBack = new JButton("Volver al Login");
        
        buttonPanel.add(btnRegister);
        buttonPanel.add(btnBack);
        
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Event Listeners
        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });
        
        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goBackToLogin();
            }
        });
    }
    
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void register() {
        String nombre = txtNombre.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        
        // Validaciones básicas
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor complete todos los campos", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Las contraseñas no coinciden", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtConfirmPassword.setText("");
            return;
        }
        
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, 
                "La contraseña debe tener al menos 6 caracteres", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Intentar registrar
        if (authController.register(nombre, email, password, confirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Registro exitoso", 
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
            openDashboard();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Error en el registro. El email ya existe.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openDashboard() {
        if (authController.isAdmin()) {
            new AdminDashboardView().setVisible(true);
        } else {
            new PatientDashboardView().setVisible(true);
        }
    }
    
    private void goBackToLogin() {
        LoginView loginView = new LoginView();
        loginView.setVisible(true);
        dispose();
    }
}
