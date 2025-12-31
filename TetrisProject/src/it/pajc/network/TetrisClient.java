package it.pajc.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Simple client for the {@link TetrisServer}. It connects to the server and
 * allows sending and receiving text messages. The networking layer is kept
 * generic so it can later be integrated with the game logic. Per la generazione
 * del Javadoc viene fornita anche una descrizione in italiano del ruolo del
 * client TCP utilizzato dal gioco per comunicare con il server multiplayer.
 */
public class TetrisClient {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    /**
     * Crea e apre una nuova connessione verso il server specificato.
     *
     * @param host indirizzo del server remoto
     * @param port porta del servizio
     * @throws IOException se la connessione non può essere stabilita
     */
    public TetrisClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    /**
     * Sends a raw text message to the server.
     */
    public void send(String message) {
        out.println(message);
    }

    /**
     * Starts a background thread that listens for incoming messages.
     */
    public void listen(MessageHandler handler) {
        Thread t = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    handler.onMessage(line);
                }
            } catch (IOException e) {
                handler.onMessage("Connection closed: " + e.getMessage());
            }
        }, "client-listener");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Chiude la connessione di rete rilasciando tutte le risorse.
     */
    public void close() throws IOException {
        socket.close();
    }

    /**
     * Callback funzionale invocata per ogni messaggio ricevuto dal server.
     */
    public interface MessageHandler {
        void onMessage(String message);
    }

    /**
     * Metodo di esempio che consente di testare rapidamente il client da linea
     * di comando.
     */
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 12345;
        TetrisClient client = new TetrisClient(host, port);
        client.listen(System.out::println);

        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = console.readLine()) != null) {
            client.send(line);
        }
        client.close();
    }
}