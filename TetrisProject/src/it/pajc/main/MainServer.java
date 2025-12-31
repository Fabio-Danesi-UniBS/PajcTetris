package it.pajc.main;

/**
 * Punto di ingresso semplificato per avviare solo il server multiplayer.
 */
public class MainServer {

	/**
     * Avvia il server Tetris su una porta predefinita eseguendolo su un thread dedicato.
     *
     * @param args argomenti da linea di comando (ignorati)
     */
	public static void main(String[] args) {

		int ONLINE_SERVER_PORT = 12345;
		
	        new Thread(()->{
	            try {
	                //new it.pajc.network.TetrisServer(12345).start();
	                new it.pajc.network.TetrisServer(ONLINE_SERVER_PORT).start();
	            } catch (Exception ex) {
	                ex.printStackTrace();
	            }
	        }).start();
		
	}

}
