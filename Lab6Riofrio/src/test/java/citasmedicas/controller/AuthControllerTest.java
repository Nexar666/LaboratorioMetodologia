package citasmedicas.controller;

import citasmedicas.model.Database;
import citasmedicas.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class AuthControllerTest {
    
    private AuthController authController;
    private Database database;
    
    @BeforeEach
    void setUp() {
        // Resetear la base de datos antes de cada prueba
        Database instance = Database.getInstance();
        // Limpiar usuario actual
        instance.logout();
        
        authController = new AuthController();
        database = Database.getInstance();
    }
    
    @Test
    @DisplayName("Login exitoso con credenciales válidas")
    void testLoginExitoso() {
        // Arrange
        String email = "paciente@mail.com";
        String password = "123456";
        
        // Act
        boolean resultado = authController.login(email, password);
        
        // Assert
        assertTrue(resultado, "El login debería ser exitoso");
        assertNotNull(database.getCurrentUser(), "Debe haber un usuario autenticado");
        assertEquals("patient", database.getCurrentUser().getRole(), "El rol debería ser 'patient'");
    }
    
    @Test
    @DisplayName("Login fallido con contraseña incorrecta")
    void testLoginContraseñaIncorrecta() {
        // Arrange
        String email = "paciente@mail.com";
        String password = "passwordIncorrecta";
        
        // Act
        boolean resultado = authController.login(email, password);
        
        // Assert
        assertFalse(resultado, "El login debería fallar");
        assertNull(database.getCurrentUser(), "No debería haber usuario autenticado");
    }
    
    @Test
    @DisplayName("Login fallido con email inválido")
    void testLoginEmailInvalido() {
        // Arrange
        String email = "emailinvalido";
        String password = "123456";
        
        // Act
        boolean resultado = authController.login(email, password);
        
        // Assert
        assertFalse(resultado, "El login debería fallar con email inválido");
    }
    
    @Test
    @DisplayName("Login fallido con email inexistente")
    void testLoginEmailNoExistente() {
        // Arrange
        String email = "noexiste@mail.com";
        String password = "123456";
        
        // Act
        boolean resultado = authController.login(email, password);
        
        // Assert
        assertFalse(resultado, "El login debería fallar con email no registrado");
    }
    
    @Test
    @DisplayName("Login exitoso como administrador")
    void testLoginAdmin() {
        // Arrange
        String email = "admin@mail.com";
        String password = "admin123";
        
        // Act
        boolean resultado = authController.login(email, password);
        
        // Assert
        assertTrue(resultado, "El login de admin debería ser exitoso");
        assertNotNull(database.getCurrentUser(), "Debe haber un usuario autenticado");
        assertEquals("admin", database.getCurrentUser().getRole(), "El rol debería ser 'admin'");
    }
    
    @Test
    @DisplayName("Registro exitoso de nuevo usuario")
    void testRegistroExitoso() {
        // Arrange
        String nombre = "Nuevo Paciente";
        String email = "nuevo@mail.com";
        String password = "nueva123";
        String confirmPassword = "nueva123";
        
        // Act
        boolean resultado = authController.register(nombre, email, password, confirmPassword);
        
        // Assert
        assertTrue(resultado, "El registro debería ser exitoso");
        assertNotNull(database.getCurrentUser(), "Debe haber un usuario autenticado");
        assertEquals(email, database.getCurrentUser().getEmail(), "El email debería coincidir");
        assertEquals("patient", database.getCurrentUser().getRole(), "El rol debería ser 'patient'");
    }
    
    @Test
    @DisplayName("Registro fallido por email ya existente")
    void testRegistroEmailExistente() {
        // Arrange
        String nombre = "Otro Paciente";
        String email = "paciente@mail.com"; // Email ya existente
        String password = "123456";
        String confirmPassword = "123456";
        
        // Act
        boolean resultado = authController.register(nombre, email, password, confirmPassword);
        
        // Assert
        assertFalse(resultado, "El registro debería fallar por email existente");
    }
    
    @Test
    @DisplayName("Registro fallido por contraseñas no coinciden")
    void testRegistroContraseñasNoCoinciden() {
        // Arrange
        String nombre = "Nuevo Paciente";
        String email = "otro@mail.com";
        String password = "password1";
        String confirmPassword = "password2"; // Diferente
        
        // Act
        boolean resultado = authController.register(nombre, email, password, confirmPassword);
        
        // Assert
        assertFalse(resultado, "El registro debería fallar por contraseñas diferentes");
    }
    
    @Test
    @DisplayName("Registro fallido por contraseña muy corta")
    void testRegistroContraseñaCorta() {
        // Arrange
        String nombre = "Nuevo Paciente";
        String email = "corto@mail.com";
        String password = "123"; // Solo 3 caracteres
        String confirmPassword = "123";
        
        // Act
        boolean resultado = authController.register(nombre, email, password, confirmPassword);
        
        // Assert
        assertFalse(resultado, "El registro debería fallar por contraseña corta");
    }
    
    @Test
    @DisplayName("Registro fallido por nombre inválido")
    void testRegistroNombreInvalido() {
        // Arrange
        String nombre = "A"; // Nombre muy corto
        String email = "nombrecorto@mail.com";
        String password = "123456";
        String confirmPassword = "123456";
        
        // Act
        boolean resultado = authController.register(nombre, email, password, confirmPassword);
        
        // Assert
        assertFalse(resultado, "El registro debería fallar por nombre inválido");
    }
    
    @Test
    @DisplayName("Logout exitoso")
    void testLogout() {
        // Arrange - Primero hacemos login
        authController.login("paciente@mail.com", "123456");
        assertNotNull(database.getCurrentUser(), "Debe haber usuario autenticado");
        
        // Act
        authController.logout();
        
        // Assert
        assertNull(database.getCurrentUser(), "No debería haber usuario autenticado después del logout");
    }
    
    @Test
    @DisplayName("Verificar estado de autenticación")
    void testIsLoggedIn() {
        // Inicialmente no logueado
        assertFalse(authController.isLoggedIn(), "Inicialmente no debería estar logueado");
        
        // Después de login
        authController.login("paciente@mail.com", "123456");
        assertTrue(authController.isLoggedIn(), "Debería estar logueado después del login");
        
        // Después de logout
        authController.logout();
        assertFalse(authController.isLoggedIn(), "No debería estar logueado después del logout");
    }
    
    @Test
    @DisplayName("Verificar rol de usuario")
    void testRoles() {
        // Login como paciente
        authController.login("paciente@mail.com", "123456");
        assertTrue(authController.isPatient(), "Debería ser paciente");
        assertFalse(authController.isAdmin(), "No debería ser admin");
        authController.logout();
        
        // Login como admin
        authController.login("admin@mail.com", "admin123");
        assertFalse(authController.isPatient(), "No debería ser paciente");
        assertTrue(authController.isAdmin(), "Debería ser admin");
    }
    
    @Test
    @DisplayName("Obtener usuario actual")
    void testGetCurrentUser() {
        // Inicialmente null
        assertNull(authController.getCurrentUser(), "Inicialmente debería ser null");
        
        // Después de login
        authController.login("paciente@mail.com", "123456");
        User usuario = authController.getCurrentUser();
        assertNotNull(usuario, "Debería retornar un usuario");
        assertEquals("paciente@mail.com", usuario.getEmail(), "El email debería coincidir");
    }
}