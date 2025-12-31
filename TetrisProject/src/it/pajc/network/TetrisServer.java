package it.pajc.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Server che accetta i client in ordine di arrivo e li accoppia a due a due,
 * inoltrando i messaggi di gioco in entrambe le direzioni. Ogni coppia è
 * gestita in modo indipendente così da permettere più partite in parallelo.
 */
public class TetrisServer {

    private final int port;

    /**
     * Crea un server in ascolto sulla porta specificata.
     */
    public TetrisServer(int port) {
        this.port = port;
    }

    /**
     * Avvia il ciclo di ascolto ed attende la connessione di due giocatori.
     * Una volta connessi, crea due thread che rilanciano i messaggi.
     */
    /*public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Waiting for players on port " + port + "...");
            Socket player1 = serverSocket.accept();
            System.out.println("Player 1 connected: " + player1.getInetAddress());
            Socket player2 = serverSocket.accept();
            System.out.println("Player 2 connected: " + player2.getInetAddress());

            // Scambio di messaggi in entrambe le direzioni
            Thread t1 = new Thread(new RelayHandler(player1, player2), "relay-1-2");
            Thread t2 = new Thread(new RelayHandler(player2, player1), "relay-2-1");
            t1.start();
            t2.start();

            try {
                t1.join();
                t2.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }*/
    
    /**
     * Avvia il ciclo di ascolto accoppiando i client secondo l'ordine di
     * connessione. Ogni coppia viene gestita in un thread indipendente per
     * consentire partite parallele.
     */
    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Waiting for players on port " + port + "...");

            Socket waitingPlayer = null;
            int matchCounter = 1;

            while (true) {
                Socket player = serverSocket.accept();
                System.out.println("Player connected: " + describe(player));

                if (waitingPlayer == null || waitingPlayer.isClosed()) {
                    closeQuietly(waitingPlayer);
                    waitingPlayer = player;
                    System.out.println("Player " + describe(player)
                            + " is waiting for an opponent...");
                    continue;
                }

                Socket player1 = waitingPlayer;
                Socket player2 = player;
                waitingPlayer = null;

                int matchId = matchCounter++;
                System.out.println("Starting match " + matchId + " between "
                        + describe(player1) + " and " + describe(player2));

                Thread matchThread = new Thread(new GameSession(player1, player2, matchId),
                        "match-" + matchId);
                matchThread.start();
            }
        }
    }

    private static String describe(Socket socket) {
        if (socket == null) {
            return "unknown";
        }
        return socket.getInetAddress() + ":" + socket.getPort();
    }

    private static class GameSession implements Runnable {
        private final Socket player1;
        private final Socket player2;
        private final int matchId;

        GameSession(Socket player1, Socket player2, int matchId) {
            this.player1 = player1;
            this.player2 = player2;
            this.matchId = matchId;
        }

        @Override
        public void run() {
            Thread t1 = new Thread(new RelayHandler(player1, player2),
                    "relay-" + matchId + "-1-2");
            Thread t2 = new Thread(new RelayHandler(player2, player1),
                    "relay-" + matchId + "-2-1");
            t1.start();
            t2.start();

            try {
                t1.join();
                t2.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                closeQuietly(player1);
                closeQuietly(player2);
                System.out.println("Match " + matchId + " finished.");
            }
        }
    }

    private static void closeQuietly(Socket socket) {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Gestisce la copia dei messaggi da un socket all'altro.
     */
    private static class RelayHandler implements Runnable {
        private final Socket from;
        private final Socket to;

        RelayHandler(Socket from, Socket to) {
            this.from = from;
            this.to = to;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(from.getInputStream()));
                 PrintWriter out = new PrintWriter(to.getOutputStream(), true)) {
                String line;
                while ((line = in.readLine()) != null) {
                    out.println(line);
                }
            } catch (IOException e) {
                System.err.println("Connection closed: " + e.getMessage());
            } finally {
                try { from.close(); } catch (IOException ignored) {}
                try { to.close(); } catch (IOException ignored) {}
            }
        }
    }

    /**
     * Avvio di esempio del server da linea di comando.
     */
    public static void main(String[] args) {
        int port = 12345;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        try {
            new TetrisServer(port).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
