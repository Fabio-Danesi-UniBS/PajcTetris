package it.pajc.main;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Finestra modale utilizzata per mostrare i risultati al termine di una partita.
 */
public class GameOverDialog extends JDialog {
	
	/**
     * Contenitore immutabile per i risultati di un singolo giocatore.
     */
	public static class PlayerScore {
        private final String playerName;
        private final int score;
        private final int linesCleared;
        private final int level;

        /**
         * Crea un oggetto descrittivo delle statistiche finali di un giocatore.
         *
         * @param playerName nome del giocatore
         * @param score punteggio ottenuto
         * @param linesCleared linee eliminate
         * @param level livello raggiunto
         */
        public PlayerScore(String playerName, int score, int linesCleared, int level) {
                this.playerName = playerName;
                this.score = score;
                this.linesCleared = linesCleared;
                this.level = level;
        }

        /**
         * @return il nome del giocatore a cui appartengono le statistiche.
         */
        public String getPlayerName() {
                return playerName;
        }

        /**
         * @return il punteggio totale.
         */
        public int getScore() {
                return score;
        }

        /**
         * @return il numero di linee eliminate.
         */
        public int getLinesCleared() {
                return linesCleared;
        }

        /**
         * @return il livello raggiunto.
         */
        public int getLevel() {
                return level;
        }
	}

	/**
     * Crea e configura la finestra con i punteggi finali e i pulsanti di azione.
     *
     * @param owner finestra principale proprietaria del dialogo
     * @param scores elenco dei punteggi da mostrare
     * @param showRetryButton se visualizzare il pulsante di rigioco
     * @param retryAction azione da eseguire al click su "Rigioca"
     * @param menuAction azione da eseguire al rientro al menu principale
     */
	public GameOverDialog(JFrame owner, List<PlayerScore> scores, boolean showRetryButton,
        Runnable retryAction, Runnable menuAction) {
                super(owner, "Risultati partita", true);

                setLayout(new BorderLayout(10, 10));
                setResizable(false);

                JLabel title = new JLabel("Punteggi finali");
                title.setHorizontalAlignment(SwingConstants.CENTER);
                title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
                add(title, BorderLayout.NORTH);

                JPanel scorePanel = new JPanel(new GridLayout(scores.size(), 1, 10, 10));
                for (PlayerScore entry : scores) {
                        
                        String labelText = String.format("%s  |  Level: %d  |  Lines: %d  |  Score: %d  ",
                                entry.getPlayerName(), entry.getLevel(), entry.getLinesCleared(),
                                entry.getScore());
                        JLabel label = new JLabel(labelText);
                        label.setHorizontalAlignment(SwingConstants.CENTER);
                        label.setFont(label.getFont().deriveFont(Font.PLAIN, 18f));
                        scorePanel.add(label);
                }
                add(scorePanel, BorderLayout.CENTER);

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

                if (showRetryButton && retryAction != null) {
                        JButton retryButton = new JButton("Rigioca");
                        retryButton.addActionListener(e -> {
                                dispose();
                                retryAction.run();
                        });
                        buttonPanel.add(retryButton);
                }

                JButton menuButton = new JButton("Torna al menu");
                menuButton.addActionListener(e -> {
                        dispose();
                        if (menuAction != null) {
                                menuAction.run();
                        }
                });
                buttonPanel.add(menuButton);

                add(buttonPanel, BorderLayout.SOUTH);

                pack();
                setLocationRelativeTo(owner);
        }
}