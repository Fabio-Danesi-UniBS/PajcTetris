package it.pajc.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.SwingUtilities;
import java.util.function.Consumer;

import it.pajc.controller.KeyHandler;
import it.pajc.network.GameStateMessage;
import it.pajc.view.GameRenderer;
import javax.swing.JPanel;

/**
 * Pannello principale che gestisce il ciclo di gioco di una singola partita.
 * Ospita il {@link PlayManager} responsabile della logica e coordina input,
 * rendering e notifica dello stato verso eventuali listener remoti.
 */
public class GamePanel extends JPanel implements Runnable{

	public static final int WIDTH=700;//Dimensione logica di base
    public static final int HEIGHT=700;

    final int FPS=60;
    Thread gameThread;

    PlayManager pm;
    private GameRenderer renderer;
    private final Player player;
    private final GameOverListener gameOverListener;
    private volatile boolean gameOverHandled;

    private final boolean passiveMode;
    private KeyHandler keyHandler;
    private Consumer<GameStateMessage> stateListener;

    /**
     * Crea un pannello di gioco in modalit attiva.
     *
     * @param keyHandler gestore dell'input da tastiera
     * @param player informazioni del giocatore associato
     * @param gameOverListener callback invocata al termine della partita
     */
    public GamePanel(KeyHandler keyHandler, Player player, GameOverListener gameOverListener) {
        this(keyHandler, player, gameOverListener, null, false);
    }

    /**
     * Crea un pannello di gioco con un seed deterministico per la generazione
     * dei tetramini.
     *
     * @param keyHandler gestore dell'input da tastiera
     * @param player informazioni del giocatore associato
     * @param gameOverListener callback invocata al termine della partita
     * @param randomSeed seed da utilizzare per la generazione casuale
     */
    public GamePanel(KeyHandler keyHandler, Player player, GameOverListener gameOverListener, Long randomSeed) {
        this(keyHandler, player, gameOverListener, randomSeed, false);
    }

    /**
     * Crea un pannello di gioco con possibilit di funzionare in modalit passiva.
     *
     * @param keyHandler gestore dell'input da tastiera
     * @param player informazioni del giocatore associato
     * @param gameOverListener callback invocata al termine della partita
     * @param randomSeed seed da utilizzare per la generazione casuale
     * @param passiveMode {@code true} se il pannello deve solo visualizzare lo stato
     */
    public GamePanel(KeyHandler keyHandler, Player player, GameOverListener gameOverListener, Long randomSeed, boolean passiveMode) {
        KeyHandler effectiveKeyHandler = keyHandler != null ? keyHandler : new KeyHandler(1);
        this.keyHandler = effectiveKeyHandler;
        this.player = player;
        this.gameOverListener = gameOverListener;
        this.passiveMode = passiveMode;

        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.black);
        this.setLayout(null);

        if (!passiveMode && effectiveKeyHandler != null) {
            this.addKeyListener(effectiveKeyHandler);
        }
        this.setFocusable(true);

        pm = new PlayManager(player, effectiveKeyHandler, randomSeed);
        renderer = new GameRenderer(pm);
    }
	
    /**
     * Avvia il ciclo di gioco in un nuovo thread dedicato.
     */
	public void launchGame() {

		gameThread = new Thread(this);
		gameThread.start();
		System.out.println(gameThread.getName());//
		
	}

	/**
     * Esegue il classico game loop: aggiorna la logica, ridisegna la scena e
     * monitora la condizione di game over.
     */
	@Override
	public void run() {

		//gameloop
		double drawInterval = 1000000000/FPS;
		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;
		
		while(gameThread!=null) {
			currentTime = System.nanoTime();
			
			delta += (currentTime - lastTime)/ drawInterval;
			lastTime = currentTime;

			if(delta >= 1) {
                update();
                repaint();

                if (pm.isGameOver() && !gameOverHandled) {
                        gameOverHandled = true;
                        if (gameOverListener != null) {
                                SwingUtilities.invokeLater(() -> gameOverListener.onGameOver(this));
                        }
                }

                delta--;
			}
		}

	}
	
	/**
     * Aggiorna lo stato del gioco delegando la logica al {@link PlayManager} e
     * notificando eventuali listener remoti.
     */
	private void update() {
		
		if(!passiveMode && pm.getKh().isPausePressed() == false && !pm.isGameOver()) {
            pm.update();
		}

		notifyStateListener();
	}

	/**
     * Invia lo stato corrente al listener registrato, se presente.
     */
	private void notifyStateListener() {
		if (!passiveMode && stateListener != null) {
			stateListener.accept(pm.createGameStateMessage());
		}
	}

	/**
     * Ridisegna il campo di gioco adattando il contenuto alla dimensione del
     * pannello.
     */
	public void paintComponent(Graphics g) {

		super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        double scaleX = getWidth() / (double) WIDTH;
        double scaleY = getHeight() / (double) HEIGHT;
        double scale = Math.min(scaleX, scaleY);

        double translateX = (getWidth() - (WIDTH * scale)) / 2.0;
        double translateY = (getHeight() - (HEIGHT * scale)) / 2.0;

        g2.translate(translateX, translateY);
        g2.scale(scale, scale);

        renderer.render(g2);
        g2.dispose();
		
    }

	/**
     * Restituisce il giocatore associato a questo pannello.
     *
     * @return il giocatore proprietario della partita
     */
	public Player getPlayer() {
        return player;
    }

	/**
     * Restituisce il gestore della logica di gioco.
     *
     * @return l'istanza di {@link PlayManager}
     */
	public PlayManager getPlayManager() {
        return pm;
    }

	/**
     * Registra un listener per ricevere aggiornamenti dello stato di gioco.
     *
     * @param listener consumatore degli snapshot generati
     */
    public void setStateUpdateListener(Consumer<GameStateMessage> listener) {
        this.stateListener = listener;
    }

    /**
     * Applica uno snapshot remoto aggiornando la scena in modalit passiva.
     *
     * @param state stato serializzato da riprodurre
     */
    public void applyGameState(GameStateMessage state) {
        if (state == null) {
                return;
        }
        pm.applySnapshot(state);
        if (!pm.isGameOver()) {
                gameOverHandled = false;
        }
        repaint();
    }

    /**
     * Arresta il ciclo di gioco interrompendo il thread corrente.
     */
    public void stopGameLoop() {
        Thread thread = gameThread;
        gameThread = null;
        if (thread != null) {
                thread.interrupt();
        }
    }

    /**
     * Gestisce gli input manuali simulando una singola iterazione del gioco.
     */
	public void updateGame() {
        if (keyHandler != null) {
                if (keyHandler.isUpPressed()) {
                        pm.rotate();
                }

                if (keyHandler.isLeftPressed()) {
                        pm.moveLeft();
                }

                if (keyHandler.isRightPressed()) {
                        pm.moveRight();
                }

                if (keyHandler.isDownPressed()) {
                        pm.drop();
                }
        }
    }
}