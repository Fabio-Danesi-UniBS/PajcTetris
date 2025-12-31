package it.pajc.network;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Gestisce la comunicazione tra il client locale e il server per la modalità
 * multiplayer online. Si occupa di inviare i dati del giocatore locale e di
 * inoltrare gli snapshot dell'avversario alla logica di gioco, negoziando la
 * connessione e instradando i messaggi necessari alla sincronizzazione degli
 * stati tra i partecipanti.
 */
public class OnlineMultiplayerClient {

    private static final String HELLO_PREFIX = "HELLO|";
    private static final String STATE_PREFIX = "STATE|";

    private final TetrisClient client;
    private final String playerName;
    private final long randomSeed;

    private BiConsumer<String, Long> opponentReadyListener;
    private Consumer<String> connectionClosedListener;
    private Consumer<GameStateMessage> remoteStateListener;

    private final List<GameStateMessage> pendingStateMessages = new ArrayList<>();
    private volatile OpponentInfo pendingOpponentInfo;

    /**
     * Crea un nuovo client multiplayer.
     *
     * @param host        indirizzo del server remoto
     * @param port        porta TCP del server
     * @param playerName  nome del giocatore locale
     * @param randomSeed  seme da condividere con l'avversario per sincronizzare
     *                    la generazione dei pezzi
     * @throws IOException se non è possibile instaurare la connessione
     */
    public OnlineMultiplayerClient(String host, int port, String playerName, long randomSeed) throws IOException {
        this.client = new TetrisClient(host, port);
        this.playerName = sanitize(playerName);
        this.randomSeed = randomSeed;
    }

    /**
     * Avvia l'ascolto dei messaggi provenienti dal server e invia il messaggio
     * di presentazione iniziale.
     */
    public void start() {
        client.listen(this::handleMessage);
        sendHello();
    }

    /**
     * Registra un listener da notificare quando l'avversario invia il proprio
     * messaggio di saluto.
     */
    public void setOpponentReadyListener(BiConsumer<String, Long> listener) {
        this.opponentReadyListener = listener;
        OpponentInfo info = pendingOpponentInfo;
        if (listener != null && info != null) {
            listener.accept(info.name(), info.seed());
            pendingOpponentInfo = null;
        }
    }

    /**
     * Imposta un listener per ricevere gli snapshot completi dello stato di
     * gioco inviati dall'avversario.
     */
    public void setRemoteStateListener(Consumer<GameStateMessage> listener) {
        this.remoteStateListener = listener;
        if (listener != null && !pendingStateMessages.isEmpty()) {
            for (GameStateMessage state : pendingStateMessages) {
                listener.accept(state);
            }
            pendingStateMessages.clear();
        }
    }

    /**
     * Imposta un listener chiamato quando la connessione viene interrotta.
     */
    public void setConnectionClosedListener(Consumer<String> listener) {
        this.connectionClosedListener = listener;
    }

    /**
     * Chiude la connessione di rete sottostante.
     */
    public void close() throws IOException {
        client.close();
    }

    /**
     * Invia al server il messaggio di saluto contenente nome e seme del
     * giocatore.
     */
    private void sendHello() {
        client.send(HELLO_PREFIX + playerName + "|" + randomSeed);
    }

    /**
     * Smista i messaggi ricevuti in base al prefisso.
     */
    private void handleMessage(String message) {
        if (message == null) {
            return;
        }
        if (message.startsWith(HELLO_PREFIX)) {
            handleHello(message.substring(HELLO_PREFIX.length()));
        } else if (message.startsWith(STATE_PREFIX)) {
            handleStateMessage(message.substring(STATE_PREFIX.length()));
        } else if (message.startsWith("Connection closed")) {
            notifyConnectionClosed(message);
        }
    }

    /**
     * Gestisce la ricezione del messaggio di saluto dell'avversario.
     */
    private void handleHello(String payload) {
        String[] parts = payload.split("\\|", 2);
        if (parts.length != 2) {
            return;
        }
        String name = parts[0];
        try {
            long seed = Long.parseLong(parts[1]);
            if (opponentReadyListener != null) {
                opponentReadyListener.accept(name, seed);
            } else {
                pendingOpponentInfo = new OpponentInfo(name, seed);
            }
        } catch (NumberFormatException ignored) {
        }
    }
    
    /**
     * Deserializza e inoltra uno snapshot dello stato di gioco remoto.
     */
    private void handleStateMessage(String payload) {
        GameStateMessage state = GameStateMessage.deserialize(payload);
        if (state != null) {
            dispatchRemoteState(state);
        }
    }

    /**
     * Inoltra lo stato remoto al listener registrato o lo accoda per una
     * consegna successiva.
     */
    private void dispatchRemoteState(GameStateMessage state) {
        if (remoteStateListener != null) {
            remoteStateListener.accept(state);
        } else {
            pendingStateMessages.add(state);
        }
    }

    /**
     * Notifica ai listener la chiusura della connessione.
     */
    private void notifyConnectionClosed(String reason) {
        Consumer<String> listener = connectionClosedListener;
        if (listener != null) {
            listener.accept(reason);
        }
    }

    /**
     * Serializza e invia lo stato di gioco locale al server.
     */
    public void sendGameState(GameStateMessage state) {
        if (state == null) {
            return;
        }
        client.send(STATE_PREFIX + state.serialize());
    }

    /**
     * Garantisce che il nome del giocatore non contenga caratteri di separazione
     * utilizzati dal protocollo.
     */
    private String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return "Player";
        }
        return name.replace('|', '-');
    }

    /**
     * Informazioni dell'avversario ricevute in anticipo rispetto alla
     * registrazione del listener.
     */
    private record OpponentInfo(String name, long seed) { }
}