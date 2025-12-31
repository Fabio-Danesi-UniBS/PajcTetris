package it.pajc.main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JWindow;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Gestisce la visualizzazione di una schermata introduttiva a tutto schermo.
 */
public class SplashScreen {

    private final JWindow window;

    /**
     * Configura la finestra di splash adattandola alle dimensioni dello schermo.
     */
    public SplashScreen() {
        window = new JWindow();
        window.setAlwaysOnTop(true);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        window.setBounds(0, 0, screenSize.width, screenSize.height);
        
        JPanel background = new JPanel(new BorderLayout());
        background.setBackground(Color.WHITE);

        int titleFontSize = Math.max(80, screenSize.height / 6);
        
        JLabel titleLabel = new JLabel("Tetris", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        titleLabel.setForeground(Color.BLACK);

        JLabel subtitleLabel = new JLabel("di Fabio Danesi", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, Math.max(20, titleFontSize / 4)));
        subtitleLabel.setForeground(Color.BLACK);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new javax.swing.BoxLayout(textPanel, javax.swing.BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        subtitleLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        textPanel.add(Box.createVerticalGlue());
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(Math.max(20, titleFontSize / 8)));
        textPanel.add(subtitleLabel);
        textPanel.add(Box.createVerticalGlue());

        background.add(textPanel, BorderLayout.CENTER);
        window.add(background);
    }

    /**
     * Mostra la splash screen per la durata specificata ed esegue un'azione finale.
     *
     * @param durationMillis durata della visualizzazione in millisecondi
     * @param onClose azione da eseguire al termine (pu essere {@code null})
     */
    public void showSplash(int durationMillis, Runnable onClose) {
        window.setVisible(true);

        Timer timer = new Timer(durationMillis, e -> {
            window.setVisible(false);
            window.dispose();
            if (onClose != null) {
                onClose.run();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}