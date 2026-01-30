package citasmedicas.controller;

import citasmedicas.model.User;
import citasmedicas.model.Database;
import citasmedicas.util.ValidationUtil;

import java.util.List;

public class UserController {
    private Database database;
    
    public UserController() {
        this.database = Database.getInstance();
    }
    
    // Obtener todos los usuarios (admin)
    public List<User> getAllUsers() {
        if (!isAdminUser()) {
            System.out.println("Acceso denegado");
            return List.of();
        }
        
        return database.getUsers();
    }
    
    // Obtener usuario por ID
    public User getUserById(String id) {
        return database.getUserById(id);
    }
    
    // Actualizar perfil de usuario
    public boolean updateProfile(String nombre, String email, String currentPassword, 
                                String newPassword, String confirmPassword) {
        User currentUser = database.getCurrentUser();
        if (currentUser == null) {
            System.out.println("No hay usuario autenticado");
            return false;
        }
        
        // Verificar contraseña actual
        if (!currentUser.getPassword().equals(currentPassword)) {
            System.out.println("Contraseña actual incorrecta");
            return false;
        }
        
        // Validar nombre
        if (!ValidationUtil.isValidName(nombre)) {
            System.out.println("Nombre inválido");
            return false;
        }
        
        // Validar email
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("Email inválido");
            return false;
        }
        
        // Verificar si el email ya existe (excepto para el mismo usuario)
        User existingUser = database.getUserByEmail(email);
        if (existingUser != null && !existingUser.getId().equals(currentUser.getId())) {
            System.out.println("Este email ya está en uso");
            return false;
        }
        
        // Validar nueva contraseña si se proporciona
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (!ValidationUtil.isValidPassword(newPassword)) {
                System.out.println("Nueva contraseña inválida");
                return false;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                System.out.println("Las contraseñas no coinciden");
                return false;
            }
            
            currentUser.setPassword(newPassword);
        }
        
        // Actualizar datos
        currentUser.setNombre(nombre);
        currentUser.setEmail(email);
        
        // Buscar y actualizar en la base de datos
        List<User> users = database.getUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(currentUser.getId())) {
                users.set(i, currentUser);
                break;
            }
        }
        
        return true;
    }
    
    // Eliminar usuario (solo admin o el propio usuario)
    public boolean deleteUser(String userId) {
        User currentUser = database.getCurrentUser();
        if (currentUser == null) {
            System.out.println("No hay usuario autenticado");
            return false;
        }
        
        // Verificar permisos
        boolean isAdmin = "admin".equals(currentUser.getRole());
        boolean isOwnAccount = currentUser.getId().equals(userId);
        
        if (!isAdmin && !isOwnAccount) {
            System.out.println("No tienes permiso para eliminar este usuario");
            return false;
        }
        
        // No permitir eliminar el último admin
        if (isOwnAccount && isAdmin) {
            long adminCount = database.getUsers().stream()
                .filter(u -> "admin".equals(u.getRole()))
                .count();
            if (adminCount <= 1) {
                System.out.println("No puedes eliminar el único administrador");
                return false;
            }
        }
        
        // Eliminar usuario
        return database.getUsers().removeIf(u -> u.getId().equals(userId));
    }
    
    // Crear usuario (admin)
    public boolean createUser(String nombre, String email, String password, String role) {
        if (!isAdminUser()) {
            System.out.println("Solo administradores pueden crear usuarios");
            return false;
        }
        
        // Validaciones
        if (!ValidationUtil.isValidName(nombre)) {
            System.out.println("Nombre inválido");
            return false;
        }
        
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("Email inválido");
            return false;
        }
        
        if (!ValidationUtil.isValidPassword(password)) {
            System.out.println("Contraseña inválida");
            return false;
        }
        
        if (!"admin".equals(role) && !"patient".equals(role)) {
            System.out.println("Rol inválido");
            return false;
        }
        
        // Verificar si el usuario ya existe
        if (database.getUserByEmail(email) != null) {
            System.out.println("El usuario ya existe");
            return false;
        }
        
        // Crear nuevo usuario
        String id = database.generateUserId();
        User newUser = new User(id, nombre, email, password, role);
        
        return database.addUser(newUser);
    }
    
    // Verificar si es admin
    private boolean isAdminUser() {
        User currentUser = database.getCurrentUser();
        return currentUser != null && "admin".equals(currentUser.getRole());
    }
}