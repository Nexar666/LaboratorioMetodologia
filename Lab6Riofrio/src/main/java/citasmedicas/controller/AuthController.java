package citasmedicas.controller;

import citasmedicas.model.User;
import citasmedicas.model.Database;
import citasmedicas.util.ValidationUtil;

public class AuthController {
    private Database database;
    
    public AuthController() {
        this.database = Database.getInstance();
    }
    
    public boolean login(String email, String password) {
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("Email inválido");
            return false;
        }
        
        if (!ValidationUtil.isValidPassword(password)) {
            System.out.println("Contraseña inválida");
            return false;
        }
        
        User user = database.getUserByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            database.setCurrentUser(user);
            return true;
        }
        
        System.out.println("Credenciales incorrectas");
        return false;
    }
    
    public boolean register(String nombre, String email, String password, String confirmPassword) {
        // Validaciones
        if (!ValidationUtil.isValidName(nombre)) {
            System.out.println("Nombre inválido. Debe tener al menos 2 caracteres");
            return false;
        }
        
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("Email inválido");
            return false;
        }
        
        if (!ValidationUtil.isValidPassword(password)) {
            System.out.println("Contraseña inválida. Debe tener al menos 6 caracteres");
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            System.out.println("Las contraseñas no coinciden");
            return false;
        }
        
        // Verificar si el usuario ya existe
        if (database.getUserByEmail(email) != null) {
            System.out.println("Este correo ya está registrado");
            return false;
        }
        
        // Crear nuevo usuario
        String id = database.generateUserId();
        User newUser = new User(id, nombre, email, password, "patient");
        
        if (database.addUser(newUser)) {
            database.setCurrentUser(newUser);
            return true;
        }
        
        return false;
    }
    
    public void logout() {
        database.logout();
    }
    
    public User getCurrentUser() {
        return database.getCurrentUser();
    }
    
    public boolean isLoggedIn() {
        return database.getCurrentUser() != null;
    }
    
    public boolean isAdmin() {
        User currentUser = database.getCurrentUser();
        return currentUser != null && "admin".equals(currentUser.getRole());
    }
    
    public boolean isPatient() {
        User currentUser = database.getCurrentUser();
        return currentUser != null && "patient".equals(currentUser.getRole());
    }
    
}