package citasmedicas.model;

public class User {
    private String id;
    private String nombre;
    private String email;
    private String password;
    private String role; // "patient" o "admin"
    
    public User() {
    }
    
    public User(String id, String nombre, String email, String password, String role) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    @Override
    public String toString() {
        return "User{id='" + id + "', nombre='" + nombre + "', email='" + email + 
               "', role='" + role + "'}";
    }
}