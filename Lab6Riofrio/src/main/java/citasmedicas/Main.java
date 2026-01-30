package citasmedicas;

import citasmedicas.view.LoginView;

public class Main {
    public static void main(String[] args) {
        // Crear y mostrar la ventana de login
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginView().setVisible(true);
            }
        });
    }
}