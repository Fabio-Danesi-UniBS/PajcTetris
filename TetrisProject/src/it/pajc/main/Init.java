package it.pajc.main;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;
import java.awt.KeyboardFocusManager;
import java.awt.BorderLayout;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.KeyEventDispatcher;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import it.pajc.controller.KeyHandler;
import it.pajc.network.GameStateMessage;

/**
 * Finestra principale dell'applicazione che gestisce menu, modalit di gioco e flussi di rete.
 */
public class Init extends JFrame {
	
	private static final String ONLINE_SERVER_HOST = "localhost";
    private static final int ONLINE_SERVER_PORT = 12345;
    	
	private final GameButton menuPanel;
    private KeyEventDispatcher multiplayerDispatcher;
    private GamePanel activeSinglePlayerPanel;
    private GamePanel localPlayerOnePanel;
    private GamePanel localPlayerTwoPanel;
    private boolean localPlayerOneFinished;
    private boolean localPlayerTwoFinished;
    private boolean localGameOverDialogShown;
    private boolean singlePlayerRestartEnabled = true;
    
    private GamePanel onlineLocalPanel;
    private GamePanel onlineRemotePanel;
    private boolean onlineLocalFinished;
    private boolean onlineRemoteFinished;
    private boolean onlineGameOverDialogShown;
    private it.pajc.network.OnlineMultiplayerClient onlineClient;
    
    private final List<GameStateMessage> pendingRemoteStates = new ArrayList<>();
    
    private long onlineLocalSeed;
    private Player onlineLocalPlayer;
    private Player onlineRemotePlayer;
    
    /**
     * Inizializza la finestra principale configurando menu e listener.
     */
    public Init() {
        super("Tetris");
        configureWindow();
        menuPanel = new GameButton();
        menuPanel.addActionListener(e -> handleMenuSelection(e.getActionCommand()));
        showMenu();
    }

    private void configureWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(new BorderLayout());
        ensureFullScreen();
    }
    
    private void ensureFullScreen() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
	
    private void handleMenuSelection(String choice) {
        switch (choice) {
            case "Single Player" -> {
                String playerName = promptForPlayerName();
                if (playerName != null) {
                    startSinglePlayer(new Player(playerName));
                }
            }
            case "Multiplayer Local" -> startMultiplayerLocal();
            case "Multiplayer Online (CLIENT)" -> {
                String playerName = promptForPlayerName();
                if (playerName != null) {
                	startMultiplayerOnlineClient(new Player(playerName));
                }
                
            }
            case "Multiplayer Online (SERVER)" -> startServer();
            default -> {
            }
        }
    }

    private void showMenu() {
    	stopActiveGameLoops();
        removeMultiplayerDispatcher();
        getContentPane().removeAll();

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        wrapper.add(menuPanel, gbc);

        add(wrapper, BorderLayout.CENTER);
        revalidate();
        repaint();
        ensureFullScreen();

        if (!isVisible()) {
            setVisible(true);
            ensureFullScreen();
        }
    }

    private String promptForPlayerName() {
        JTextField nameField = new JTextField();
        Object[] message = {"Inserisci il tuo nome utente:", nameField};

        while (true) {
            int option = JOptionPane.showConfirmDialog(this, message, "Nome utente",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (option != JOptionPane.OK_OPTION) {
                return null;
            }

            String chosenName = nameField.getText().trim();
            if (!chosenName.isEmpty()) {
                return chosenName;
            }
            JOptionPane.showMessageDialog(this, "Il nome utente non può essere vuoto.",
                    "Attenzione", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void startSinglePlayer(Player player) {
    	startSinglePlayer(player, true);
    }

    private void startSinglePlayer(Player player, boolean allowRestart) {
        stopActiveGameLoops();
        removeMultiplayerDispatcher();
        getContentPane().removeAll();

        KeyHandler keyHandler = new KeyHandler(1);
        GamePanel gamePanel = new GamePanel(keyHandler, player, this::handleSinglePlayerGameOver);

        activeSinglePlayerPanel = gamePanel;
        singlePlayerRestartEnabled = allowRestart;

        add(gamePanel, BorderLayout.CENTER);

        revalidate();
        repaint();
        ensureFullScreen();

        gamePanel.requestFocusInWindow();
        gamePanel.launchGame();
    }

    private void startMultiplayerLocal() {
    	startMultiplayerLocal(new Player("Player 1"), new Player("Player 2"));
    }

    private void startMultiplayerLocal(Player playerOne, Player playerTwo) {
        stopActiveGameLoops();
        removeMultiplayerDispatcher();
        getContentPane().removeAll();
    
        KeyHandler keyHandler1 = new KeyHandler(1);
        KeyHandler keyHandler2 = new KeyHandler(2);

        GamePanel playerOnePanel = new GamePanel(keyHandler1, playerOne, this::handleLocalGameOver);
        GamePanel playerTwoPanel = new GamePanel(keyHandler2, playerTwo, this::handleLocalGameOver);

        localPlayerOnePanel = playerOnePanel;
        localPlayerTwoPanel = playerTwoPanel;
        localPlayerOneFinished = false;
        localPlayerTwoFinished = false;
        localGameOverDialogShown = false;

        JPanel gameContainer = new JPanel(new GridLayout(1, 2));
        gameContainer.setOpaque(false);
        gameContainer.add(playerOnePanel);
        gameContainer.add(playerTwoPanel);

        add(gameContainer, BorderLayout.CENTER);

        // Registro entrambi i KeyHandler globalmente, bypassando il limite del focus singolo
        KeyboardFocusManager kfm = KeyboardFocusManager.getCurrentKeyboardFocusManager();

        multiplayerDispatcher = (e)->{
            keyHandler1.dispatchKeyEvent(e);
            keyHandler2.dispatchKeyEvent(e);
            return false;
        };
        kfm.addKeyEventDispatcher(multiplayerDispatcher);

        revalidate();
        repaint();
        ensureFullScreen();

        playerOnePanel.requestFocusInWindow();
        playerOnePanel.requestFocusInWindow();

        playerOnePanel.launchGame();
        playerTwoPanel.launchGame();
    
    }
    
    private void startMultiplayerOnlineClient(Player localPlayer) {
        stopActiveGameLoops();
        removeMultiplayerDispatcher();
        closeOnlineClient();

        getContentPane().removeAll();

        JLabel waitingLabel = new JLabel("In attesa dell'altro giocatore...");
        waitingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(waitingLabel, BorderLayout.CENTER);

        revalidate();
        repaint();
        ensureFullScreen();

        onlineLocalPlayer = localPlayer;
        onlineLocalSeed = System.nanoTime();
        pendingRemoteStates.clear();
        onlineLocalFinished = false;
        onlineRemoteFinished = false;
        onlineGameOverDialogShown = false;
        onlineLocalPanel = null;
        onlineRemotePanel = null;

        try {
            onlineClient = new it.pajc.network.OnlineMultiplayerClient(
                    ONLINE_SERVER_HOST, ONLINE_SERVER_PORT, localPlayer.getName(), onlineLocalSeed);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Impossibile connettersi al server: " + e.getMessage(),
                    "Errore di connessione", JOptionPane.ERROR_MESSAGE);
            showMenu();
            return;
        }

        onlineClient.setOpponentReadyListener((name, seed) ->
                SwingUtilities.invokeLater(() -> setupOnlineMatch(name, seed)));
        onlineClient.setRemoteStateListener(state ->
        SwingUtilities.invokeLater(() -> handleRemoteGameState(state)));
        onlineClient.setConnectionClosedListener(reason ->
                SwingUtilities.invokeLater(() -> handleOnlineDisconnect(reason)));
        onlineClient.start();
    }

    private void setupOnlineMatch(String opponentName, long opponentSeed) {
        removeMultiplayerDispatcher();
        getContentPane().removeAll();

        KeyHandler localKeyHandler = new KeyHandler(1);
        KeyHandler remoteKeyHandler = new KeyHandler(1);

        onlineLocalPanel = new GamePanel(localKeyHandler, onlineLocalPlayer, this::handleOnlineGameOver, onlineLocalSeed);
        onlineRemotePanel = new GamePanel(new KeyHandler(1), new Player(opponentName), this::handleOnlineGameOver, opponentSeed, true);
        onlineRemotePlayer = onlineRemotePanel.getPlayer();
        
        onlineLocalPanel.setStateUpdateListener(state -> {
            if (onlineClient != null) {
                onlineClient.sendGameState(state);
            }
        });

        JPanel container = new JPanel(new GridLayout(1, 2));
        container.setOpaque(false);
        container.add(onlineLocalPanel);
        container.add(onlineRemotePanel);
        add(container, BorderLayout.CENTER);

        KeyboardFocusManager kfm = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        multiplayerDispatcher = e -> {
            int id = e.getID();
            if (id == java.awt.event.KeyEvent.KEY_PRESSED || id == java.awt.event.KeyEvent.KEY_RELEASED) {
                localKeyHandler.dispatchKeyEvent(e);
            }
            return false;
        };
        kfm.addKeyEventDispatcher(multiplayerDispatcher);

        revalidate();
        repaint();
        ensureFullScreen();

        onlineLocalPanel.requestFocusInWindow();
        onlineLocalPanel.launchGame();
        onlineRemotePanel.launchGame();

        if (onlineClient != null) {
            onlineClient.sendGameState(onlineLocalPanel.getPlayManager().createGameStateMessage());
        }
        
        if (!pendingRemoteStates.isEmpty()) {
            for (GameStateMessage state : pendingRemoteStates) {
                onlineRemotePanel.applyGameState(state);
            }
            pendingRemoteStates.clear();
        }
    }

    private void handleRemoteGameState(GameStateMessage state) {
        if (state == null) {
            return;
        }

        if (onlineRemotePanel == null) {
            pendingRemoteStates.add(state);
            return;
        }

        onlineRemotePanel.applyGameState(state);
    }

    private void handleOnlineGameOver(GamePanel panel) {
        if (panel == null) {
            return;
        }

        panel.stopGameLoop();

        if (panel == onlineLocalPanel) {
            onlineLocalFinished = true;
        } else if (panel == onlineRemotePanel) {
            onlineRemoteFinished = true;
        }

        if (onlineGameOverDialogShown) {
            return;
        }

        if (onlineLocalFinished && onlineRemoteFinished && onlineLocalPanel != null
                && onlineRemotePanel != null) {
            onlineGameOverDialogShown = true;

            List<GameOverDialog.PlayerScore> scores = new ArrayList<>();
            scores.add(createScoreForPlayer(onlineLocalPanel.getPlayer()));
            scores.add(createScoreForPlayer(onlineRemotePanel.getPlayer()));

            closeOnlineClient();
            showGameOverDialog(scores, false, null);
        }
    }

    private void handleOnlineDisconnect(String reason) {
        closeOnlineClient();

        if (onlineLocalPanel != null) {
            onlineLocalPanel.stopGameLoop();
        }
        if (onlineRemotePanel != null) {
            onlineRemotePanel.stopGameLoop();
        }

        if (onlineGameOverDialogShown) {
            return;
        }

        onlineLocalFinished = true;
        onlineRemoteFinished = true;
        onlineGameOverDialogShown = true;
        String message = (reason == null || reason.isBlank())
                ? "Connessione con l'avversario interrotta."
                : reason;
        JOptionPane.showMessageDialog(this, message, "Connessione interrotta",
                JOptionPane.WARNING_MESSAGE);
        showMenu();
    }

    private void closeOnlineClient() {
        if (onlineClient != null) {
            try {
                onlineClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            onlineClient = null;
        }
    }
    
    private void handleSinglePlayerGameOver(GamePanel panel) {
        if (panel == null) {
            return;
        }

        panel.stopGameLoop();

        Player finishedPlayer = panel.getPlayer();
        List<GameOverDialog.PlayerScore> scores = new ArrayList<>();
        scores.add(createScoreForPlayer(finishedPlayer));

        String playerName = finishedPlayer.getName();
        boolean canRestart = singlePlayerRestartEnabled;
        Runnable retryAction = canRestart ? () -> restartSinglePlayer(playerName) : null;

        showGameOverDialog(scores, canRestart, retryAction);
    }

    private void handleLocalGameOver(GamePanel panel) {
        if (panel == null) {
            return;
        }

        panel.stopGameLoop();

        if (panel == localPlayerOnePanel) {
            localPlayerOneFinished = true;
        } else if (panel == localPlayerTwoPanel) {
            localPlayerTwoFinished = true;
        }

        if (localGameOverDialogShown) {
            return;
        }

        if (localPlayerOneFinished && localPlayerTwoFinished && localPlayerOnePanel != null
                && localPlayerTwoPanel != null) {
            localGameOverDialogShown = true;

            Player playerOne = localPlayerOnePanel.getPlayer();
            Player playerTwo = localPlayerTwoPanel.getPlayer();

            List<GameOverDialog.PlayerScore> scores = new ArrayList<>();
            scores.add(createScoreForPlayer(playerOne));
            scores.add(createScoreForPlayer(playerTwo));

            String playerOneName = playerOne.getName();
            String playerTwoName = playerTwo.getName();

            showGameOverDialog(scores, true,
                    () -> restartMultiplayerLocal(playerOneName, playerTwoName));
        }
    }

    private void showGameOverDialog(List<GameOverDialog.PlayerScore> scores, boolean showRetryButton,
            Runnable retryAction) {
        GameOverDialog dialog = new GameOverDialog(this, scores, showRetryButton, retryAction, this::showMenu);
        dialog.setVisible(true);
    }

    private GameOverDialog.PlayerScore createScoreForPlayer(Player player) {
        return new GameOverDialog.PlayerScore(player.getName(), player.getScore(), player.getLinesCleared(),
                player.getLevel());
    }

    private void restartSinglePlayer(String playerName) {
        startSinglePlayer(new Player(playerName));
    }

    private void restartMultiplayerLocal(String playerOneName, String playerTwoName) {
        startMultiplayerLocal(new Player(playerOneName), new Player(playerTwoName));
    }

    private void startServer() {
        new Thread(()->{
            try {
                //new it.pajc.network.TetrisServer(12345).start();
                new it.pajc.network.TetrisServer(ONLINE_SERVER_PORT).start();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }
    
    private void stopActiveGameLoops() {
        if (activeSinglePlayerPanel != null) {
            activeSinglePlayerPanel.stopGameLoop();
            activeSinglePlayerPanel = null;
        }

        if (localPlayerOnePanel != null) {
            localPlayerOnePanel.stopGameLoop();
            localPlayerOnePanel = null;
        }

        if (localPlayerTwoPanel != null) {
            localPlayerTwoPanel.stopGameLoop();
            localPlayerTwoPanel = null;
        }
        if (onlineLocalPanel != null) {
            onlineLocalPanel.stopGameLoop();
            onlineLocalPanel = null;
        }

        if (onlineRemotePanel != null) {
            onlineRemotePanel.stopGameLoop();
            onlineRemotePanel = null;
        }

        closeOnlineClient();
        pendingRemoteStates.clear();
        onlineLocalPlayer = null;
        onlineRemotePlayer = null;
        onlineLocalSeed = 0L;
        onlineLocalFinished = false;
        onlineRemoteFinished = false;
        onlineGameOverDialogShown = false;

        localPlayerOneFinished = false;
        localPlayerTwoFinished = false;
        localGameOverDialogShown = false;
    }

    private void removeMultiplayerDispatcher() {
        if (multiplayerDispatcher != null) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager()
                    .removeKeyEventDispatcher(multiplayerDispatcher);
            multiplayerDispatcher = null;
        }
    }

}