package it.pajc.main;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.awt.event.ActionEvent;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;

/**
 * Pannello contenente il menu principale del gioco con le varie opzioni di avvio.
 */
public class GameButton extends JPanel {

	private ArrayList<ActionListener> listenerList = new ArrayList<>();

	/**
     * Crea il pannello menu con tutti i pulsanti di navigazione disponibili.
     */
	public GameButton() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setVisible(true);

        String labelText = "- Menu Principale -";
        JLabel label = new JLabel(labelText);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 40f));
        label.setAlignmentX(CENTER_ALIGNMENT);
        add(label);

        add(Box.createVerticalStrut(20));

        JButton btnSinglePlayer = new JButton("Single Player");
        btnSinglePlayer.setAlignmentX(CENTER_ALIGNMENT);
        add(btnSinglePlayer);

        add(Box.createVerticalStrut(10));

        JButton btnMultiplayerLocal = new JButton("Multiplayer Local");
        btnMultiplayerLocal.setAlignmentX(CENTER_ALIGNMENT);
        add(btnMultiplayerLocal);

        add(Box.createVerticalStrut(10));

        JButton btnMultiplayerServer = new JButton("Multiplayer Online (SERVER)");
        btnMultiplayerServer.setAlignmentX(CENTER_ALIGNMENT);
        add(btnMultiplayerServer);

        add(Box.createVerticalStrut(10));

        JButton btnMultiplayerClient = new JButton("Multiplayer Online (CLIENT)");
        btnMultiplayerClient.setAlignmentX(CENTER_ALIGNMENT);
        add(btnMultiplayerClient);

        add(Box.createVerticalStrut(10));

        JButton btnExit = new JButton("Esci");
        btnExit.setAlignmentX(CENTER_ALIGNMENT);
        add(btnExit);

        btnSinglePlayer.addActionListener(this::fireActionPerformed);
		
		btnMultiplayerLocal.addActionListener(this::fireActionPerformed);
		
		btnMultiplayerServer.addActionListener(this::fireActionPerformed);
		
		btnMultiplayerClient.addActionListener(this::fireActionPerformed);
		
		btnExit.addActionListener(e->System.exit(0));

	}
	
	/**
     * Registra un listener da notificare quando uno dei pulsanti viene premuto.
     *
     * @param l listener da aggiungere
     */
	public void addActionListener(ActionListener l) {
		listenerList.add(l);
	}
	
	/**
     * Rimuove un listener precedentemente registrato.
     *
     * @param l listener da rimuovere
     */
	public void removeActionListener(ActionListener l) {
		listenerList.remove(l);
	}
	
	/**
     * Notifica tutti i listener registrati inoltrando il comando associato al pulsante.
     *
     * @param e evento originale generato dal pulsante
     */
	private void fireActionPerformed(ActionEvent e) {
		ActionEvent newEvent = new ActionEvent(this,
		e.getID(), e.getActionCommand());
		
		for(ActionListener l: listenerList) {
			l.actionPerformed(newEvent);
		}
	}

}
