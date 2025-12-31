package it.pajc.main;

import javax.swing.SwingUtilities;

/**
 * Punto di ingresso dell'applicazione. Mostra una splash screen e avvia la finestra principale.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SplashScreen splashScreen = new SplashScreen();
            splashScreen.showSplash(3000, Init::new);
        });
    }

}