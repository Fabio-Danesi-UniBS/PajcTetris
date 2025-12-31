package it.pajc.main;

/**
 * Contratto per gli oggetti interessati a essere notificati del termine di una partita.
 */
public interface GameOverListener {
	
	/**
     * Invocato quando una partita  terminata.
     *
     * @param panel pannello di gioco che ha generato l'evento
     */
    void onGameOver(GamePanel panel);
}