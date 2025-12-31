package it.pajc.controller;

import java.awt.KeyEventDispatcher;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;

/**
 * Gestisce la tastiera per un singolo giocatore, mantenendo lo stato dei tasti
 * direzionali e della pausa e offrendo metodi di utilit per i test.
 */
public class KeyHandler implements KeyListener {

	private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean pausePressed;

    private final int playerId;

    private final Set<Integer> keysDown = new HashSet<>();
    private final Set<Integer> newlyPressedKeys = new HashSet<>();

    /**
     * Restituisce l'insieme dei tasti attualmente premuti.
     *
     * @return insieme immodificabile dei codici dei tasti premuti
     */
    public Set<Integer> getKeysDown() {
            return Collections.unmodifiableSet(new HashSet<>(keysDown));
    }

    /**
     * Crea un gestore di input per il giocatore indicato.
     *
     * @param id identificativo del giocatore (1 o 2)
     */
    public KeyHandler(int id) {
            this.playerId = id;
    }

    /**
     * Implementa l'interfaccia {@link KeyEventDispatcher} per integrare il gestore
     * con la coda eventi globale.
     *
     * @param e evento tastiera da elaborare
     * @return sempre {@code false} per consentire ulteriore propagazione
     */
    public boolean dispatchKeyEvent(KeyEvent e) {

        switch (e.getID()) {
            case KeyEvent.KEY_PRESSED -> keyPressed(e);
            case KeyEvent.KEY_RELEASED -> keyReleased(e);
        }
        return false; // non consumiamo l'evento
    }
	
    /**
     * @return {@code true} se il tasto per ruotare/spostare in alto e' premuto.
     */
	public boolean isUpPressed() {
		return upPressed;
	}

	/**
     * @return {@code true} se il tasto per la discesa rapida e' premuto.
     */
	public boolean isDownPressed() {
		return downPressed;
	}

	/**
     * @return {@code true} se il tasto sinistro e' premuto.
     */
	public boolean isLeftPressed() {
		return leftPressed;
	}

	/**
     * @return {@code true} se il tasto destro e' premuto.
     */
	public boolean isRightPressed() {
		return rightPressed;
	}

	/**
     * @return {@code true} se il gioco si trova in pausa.
     */
	public boolean isPausePressed() {
        return pausePressed;
    }

	/**
     * Imposta direttamente lo stato di pausa.
     *
     * @param pausePressed {@code true} per attivare la pausa
     */
	public void setPausePressed(boolean pausePressed) {
		this.pausePressed = pausePressed;
	}

	/**
     * Consuma l'evento di pressione del tasto alto registrato in precedenza.
     *
     * @return {@code true} se un evento era disponibile
     */
	public boolean consumeUpPress() {
        return consumeKey(getUpKeyCode());
	}
	
	/**
     * Consuma l'evento di pressione del tasto basso registrato in precedenza.
     *
     * @return {@code true} se un evento era disponibile
     */
	public boolean consumeDownPress() {
        return consumeKey(getDownKeyCode());
	}
	
	/**
     * Consuma l'evento di pressione del tasto sinistro registrato in precedenza.
     *
     * @return {@code true} se un evento era disponibile
     */
	public boolean consumeLeftPress() {
        return consumeKey(getLeftKeyCode());
	}
	
	/**
     * Consuma l'evento di pressione del tasto destro registrato in precedenza.
     *
     * @return {@code true} se un evento era disponibile
     */
	public boolean consumeRightPress() {
        return consumeKey(getRightKeyCode());
}
	@Override
    public void keyTyped(KeyEvent e) {
    }
	
	/**
     * Permette di simulare la pressione di un tasto da codice (utile nei test).
     *
     * @param keyCode codice del tasto da simulare
     */
	public void pressKeyCode(int keyCode) {
        processKeyPress(keyCode, false);
    }

	/**
     * Simula il rilascio di un tasto precedentemente premuto da codice.
     *
     * @param keyCode codice del tasto da rilasciare
     */
    public void releaseKeyCode(int keyCode) {
        processKeyRelease(keyCode);
    }

    /**
     * Gestisce l'effettiva pressione di un tasto da parte dell'utente.
     */
	@Override
    public void keyPressed(KeyEvent e) {

		int code = e.getKeyCode();
        processKeyPress(code, true);

	}

	/**
     * Gestisce il rilascio di un tasto da parte dell'utente.
     */
	@Override
    public void keyReleased(KeyEvent e) {
            int code = e.getKeyCode();
            processKeyRelease(code);
}

	private boolean consumeKey(int keyCode) {
		return newlyPressedKeys.remove(keyCode);
    }

	private void processKeyPress(int code, boolean logPause) {
        boolean isNewPress = keysDown.add(code);
        if (isNewPress) {
            newlyPressedKeys.add(code);
            if (isPauseKey(code)) {
                    pausePressed = !pausePressed;
                    if (logPause) {
                            System.out.println(playerId == 1 ? "Pausa Space" : "Pausa Enter");
                    }
            }
		}

		updateDirectionalState();
	}

	private void processKeyRelease(int code) {
		if(keysDown.remove(code)) {
            newlyPressedKeys.remove(code);
            updateDirectionalState();
		}
	}

	private void updateDirectionalState() {
		upPressed = keysDown.contains(getUpKeyCode());
		downPressed = keysDown.contains(getDownKeyCode());
		leftPressed = keysDown.contains(getLeftKeyCode());
		rightPressed = keysDown.contains(getRightKeyCode());
	}

	private boolean isPauseKey(int code) {
		return (playerId == 1 && code == KeyEvent.VK_SPACE)
            || (playerId == 2 && code == KeyEvent.VK_ENTER);
	}

	private int getUpKeyCode() {
		return playerId == 1 ? KeyEvent.VK_W : KeyEvent.VK_I;
	}

	private int getDownKeyCode() {
		return playerId == 1 ? KeyEvent.VK_S : KeyEvent.VK_K;
	}

	private int getLeftKeyCode() {
		return playerId == 1 ? KeyEvent.VK_A : KeyEvent.VK_J;
	}

	private int getRightKeyCode() {
		return playerId == 1 ? KeyEvent.VK_D : KeyEvent.VK_L;
	}

}
