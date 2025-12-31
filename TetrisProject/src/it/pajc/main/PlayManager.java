package it.pajc.main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.List;
import it.pajc.network.GameStateMessage;
import it.pajc.network.GameStateMessage.BlockState;
import it.pajc.controller.KeyHandler;
import it.pajc.mino.*;

/**
 * Gestisce la logica principale della partita di Tetris.
 * Contiene lo stato dell'area di gioco, i tetramini correnti e futuri,
 * calcola le collisioni e aggiorna punteggio, livello e linee eliminate.
 */
public class PlayManager {

	public final int WIDTH = 360;//12 colonne
    public final int HEIGHT = 600;//20 righe

    private int left_x;
    private int right_x;
    private int top_y;
    private int bottom_y;

    private Mino currentMino;
    public final int MINO_START_X;
    public final int MINO_START_Y;

    private Mino nextMino;
    public final int NEXTMINO_X;
    public final int NEXTMINO_Y;

    private KeyHandler kh;
    private final Player player;
    private final Random random;

    public final List<Block> staticBlocks = new ArrayList<Block>();

    public int dropInterval = 60;//Il mino cade di 60 pixel in 1 secondo!
    private boolean gameOver;

    private boolean effectCounterOn;
    private int effectCounter;
    private final List<Integer> effectY = new ArrayList<Integer>();

    /**
     * Sposta il tetramino corrente di una cella verso sinistra se possibile.
     */
    public void moveLeft() {
        currentMino.checkMovementCollision();
        if (!currentMino.leftCollision && currentMino.active) {
            for (Block block : currentMino.b) {
                block.x -= Block.SIZE;
            }
        }
    }

    /**
     * Sposta il tetramino corrente di una cella verso destra se possibile.
     */
    public void moveRight() {
        currentMino.checkMovementCollision();
        if (!currentMino.rightCollision && currentMino.active) {
            for (Block block : currentMino.b) {
                block.x += Block.SIZE;
            }
        }
    }

    /**
     * Fa cadere il tetramino corrente di una cella verso il basso se non ci
     * sono collisioni.
     */
    public void drop() {
        currentMino.checkMovementCollision();
        if (!currentMino.bottomCollision && currentMino.active) {
        	if (!currentMino.canMoveBy(0, Block.SIZE)) {
                currentMino.bottomCollision = true;
                currentMino.deactivating = true;
                return;
            }
            for (Block block : currentMino.b) {
                block.y += Block.SIZE;
            }
        }
    }

    /**
     * Ruota il tetramino corrente passando alla direzione successiva.
     */
    public void rotate() {
        switch (currentMino.direction) {
            case 1: currentMino.getDirection2(); break;
            case 2: currentMino.getDirection3(); break;
            case 3: currentMino.getDirection4(); break;
            case 4: currentMino.getDirection1(); break;
        }
        currentMino.updateXY(currentMino.direction);
    }

    /**
     * @return coordinata X del bordo sinistro del campo di gioco.
     */
    public int getLeft_x() {
            return left_x;
    }

    /**
     * Imposta la coordinata X del bordo sinistro del campo di gioco.
     *
     * @param left_x nuova coordinata X
     */
    public void setLeft_x(int left_x) {
            this.left_x = left_x;
    }

    /**
     * @return coordinata X del bordo destro del campo di gioco.
     */
    public int getRight_x() {
            return right_x;
    }

    /**
     * Imposta la coordinata X del bordo destro del campo di gioco.
     *
     * @param right_x nuova coordinata X
     */
    public void setRight_x(int right_x) {
            this.right_x = right_x;
    }

    /**
     * @return coordinata Y del bordo superiore del campo di gioco.
     */
    public int getTop_y() {
            return top_y;
    }

    /**
     * Imposta la coordinata Y del bordo superiore del campo di gioco.
     *
     * @param top_y nuova coordinata Y
     */
    public void setTop_y(int top_y) {
            this.top_y = top_y;
    }

    /**
     * @return coordinata Y del bordo inferiore del campo di gioco.
     */
    public int getBottom_y() {
            return bottom_y;
    }

    /**
     * Imposta la coordinata Y del bordo inferiore del campo di gioco.
     *
     * @param bottom_y nuova coordinata Y
     */
    public void setBottom_y(int bottom_y) {
            this.bottom_y = bottom_y;
    }

    /**
     * @return la larghezza del campo di gioco.
     */
    public int getPlayfieldWidth() {
        return WIDTH;
    }

    /**
     * @return l'altezza del campo di gioco.
     */
    public int getPlayfieldHeight() {
        return HEIGHT;
    }

    /**
     * @return il gestore dell'input utilizzato dalla partita.
     */
    public KeyHandler getKh() {
            return kh;
    }

    /**
     * Aggiorna il gestore dell'input da utilizzare per la partita.
     *
     * @param kh nuovo handler da associare
     */
    public void setKh(KeyHandler kh) {
            this.kh = kh;
    }

    /**
     * Crea un gestore di gioco utilizzando un generatore casuale non
     * deterministico.
     *
     * @param player giocatore associato
     * @param key gestore dell'input
     */
    public PlayManager(Player player, KeyHandler key) {
    	this(player, key, null);
    }

    /**
     * Crea un gestore di gioco consentendo di specificare un seed deterministico.
     *
     * @param player giocatore associato
     * @param key gestore dell'input
     * @param randomSeed seed per il generatore casuale, {@code null} per casuale
     */
    public PlayManager(Player player, KeyHandler key, Long randomSeed) {

        this.player = player;
        this.kh = key;
        this.random = randomSeed != null ? new Random(randomSeed) : new Random();
		
        left_x = 20;
        right_x = left_x + WIDTH;
        top_y = 20;
        bottom_y = top_y + HEIGHT;

        MINO_START_X = left_x + (WIDTH/2) - Block.SIZE;
        MINO_START_Y = top_y + Block.SIZE;

        NEXTMINO_X = right_x + 127;
        NEXTMINO_Y = top_y + 510;

        currentMino = pickMino();
        currentMino.setXY(MINO_START_X, MINO_START_Y);

        nextMino = pickMino();
        nextMino.setXY(NEXTMINO_X, NEXTMINO_Y);

    }

    /**
     * @return il giocatore associato a questa partita.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Estrae casualmente un nuovo tetramino.
     *
     * @return il nuovo {@link Mino} generato
     */
    private Mino pickMino() {

        Mino mino = null;

        switch(random.nextInt(7)) {

                case 0: mino = new Mino_L1(this);
                break;

                case 1: mino = new Mino_L2(this);
                break;

                case 2: mino = new Mino_Square(this);
                break;

                case 3: mino = new Mino_Bar(this);
                break;

                case 4: mino = new Mino_T(this);
                break;

                case 5: mino = new Mino_Z1(this);
                break;

                case 6: mino = new Mino_Z2(this);
                break;

        }

        return mino;
    }

    /**
     * Aggiorna lo stato di gioco gestendo blocchi statici, punteggi e nuovi tetramini.
     */
    public void update() {

    	if (currentMino == null) {
            return;
        }
    	
        if(currentMino.active == false) {
        	Mino lockedMino = currentMino;

                staticBlocks.add(currentMino.b[0]);
                staticBlocks.add(currentMino.b[1]);
                staticBlocks.add(currentMino.b[2]);
                staticBlocks.add(currentMino.b[3]);

                lockedMino.deactivating = false;

                Mino candidateMino = nextMino;
                candidateMino.setXY(MINO_START_X, MINO_START_Y);

                if(isSpawnBlocked(candidateMino)) {
                    candidateMino.setXY(NEXTMINO_X, NEXTMINO_Y);
                    gameOver = true;
                    currentMino = null;
                    return;
                }
                currentMino = candidateMino;

                nextMino = pickMino();
                nextMino.setXY(NEXTMINO_X, NEXTMINO_Y);

                checkDelete();

        }else {

                currentMino.update();

        }

    }

    /**
     * Controlla la presenza di linee complete e aggiorna punteggi ed effetti grafici.
     */
    private void checkDelete() {

        int x = left_x;
        int y = top_y;
        int blockCount = 0;
        int lineCount = 0;//Conta linee

        while(x < right_x && y < bottom_y) {

                for(int i = 0; i < staticBlocks.size(); i++) {

                        if(staticBlocks.get(i).x == x && staticBlocks.get(i).y == y) {

                                blockCount++;

                        }

                }

                x += Block.SIZE;

                if(x == right_x) {

                        if(blockCount == 12) {//12  il numero di elementi massimi per riga!

                                effectCounterOn = true;//Effetto di cancellazione
                                effectY.add(y);

                                for(int i = staticBlocks.size()-1; i>-1; i--) {

                                        if(staticBlocks.get(i).y == y) {
                                                staticBlocks.remove(i);
                                        }

                                }

                                lineCount++;
                                player.addClearedLines(1);

                                if(player.getLinesCleared() % 10 == 0 && dropInterval > 1) {

                                        player.levelUp();

                                        if(dropInterval > 10) {
                                                dropInterval -= 10;
                                        } else if(dropInterval <= 10 && dropInterval >= 5) {
                                                dropInterval -= 1;
                                        }
                                }

                                for(int i = 0; i<staticBlocks.size(); i++) {

                                        if(staticBlocks.get(i).y < y) {
                                                staticBlocks.get(i).y += Block.SIZE;
                                        }

                                }

                        }

                        blockCount = 0;
                        x = left_x;
                        y += Block.SIZE;

                }

        }

        if(lineCount > 0) {

                player.addScore(10 * player.getLevel() * lineCount);
        }

    }

    /**
     * Restituisce il tetramino attualmente controllato dal giocatore.
     */
    public Mino getCurrentMino() {

        return currentMino;

    }

    /**
     * Restituisce il prossimo tetramino in coda.
     */
    public Mino getNextMino() {

        return nextMino;

    }

    /**
     * Restituisce la collezione dei blocchi ormai statici sul campo.
     */
    public List<Block> getStaticBlocks() {

        return Collections.unmodifiableList(staticBlocks);

    }

    /**
     * Indica se l'effetto di cancellazione delle linee  attivo.
     */
    public boolean isLineClearEffectActive() {

        return effectCounterOn;

    }

    /**
     * Restituisce le altezze delle linee in fase di cancellazione.
     */
    public List<Integer> getLineClearRows() {

        return Collections.unmodifiableList(effectY);

    }

    /**
     * Aggiorna il contatore dell'effetto di cancellazione e ne gestisce il termine.
     */
    public void advanceLineClearEffect() {

        if (!effectCounterOn) {

            return;

        }



        effectCounter++;

        if (effectCounter == 10) {

            effectCounterOn = false;

            effectCounter = 0;

            effectY.clear();

        }

    }

    /**
     * Indica se la partita  terminata.
     */
    public boolean isGameOver() {

        return gameOver;

    }

    /**
     * Genera casualmente un nuovo tetramino e lo imposta come corrente.
     */
    public void spawnNewMino() {
        int r = (int)(Math.random() * 7);
        switch(r) {
            case 0: currentMino = new Mino_Bar(this); break;
            case 1: currentMino = new Mino_Square(this); break;
            case 2: currentMino = new Mino_T(this); break;
            case 3: currentMino = new Mino_Z1(this); break;
            case 4: currentMino = new Mino_Z2(this); break;
            case 5: currentMino = new Mino_L1(this); break;
            case 6: currentMino = new Mino_L2(this); break;
        }
    }
    
    /**
     * Controlla che non vi siano blocchi nel punto di generazione dei nuovi pezzi.
     */
    private boolean isSpawnBlocked(Mino mino) {
        if (mino == null) {
            return false;
        }

        for (Block staticBlock : staticBlocks) {
            for (Block block : mino.b) {
                if (block.x == staticBlock.x && block.y == staticBlock.y) {
                    return true;
                }
            }
        }

        return false;
    }
    
    /**
     * Crea uno snapshot serializzabile dello stato di gioco corrente.
     *
     * @return lo {@link GameStateMessage} rappresentante lo stato attuale
     */
    public GameStateMessage createGameStateMessage() {
        return GameStateMessage.fromPlayManager(this);
    }

    /**
     * Applica uno stato ricevuto, aggiornando giocatore, tetramini e blocchi statici.
     *
     * @param state stato di gioco ricevuto da un altro client
     */
    public void applySnapshot(GameStateMessage state) {
        if (state == null) {
            return;
        }

        player.setScore(state.score());
        player.setLinesCleared(state.linesCleared());
        player.setLevel(state.level());

        kh.setPausePressed(state.paused());
        gameOver = state.gameOver();

        if (currentMino != null) {
            currentMino.active = state.currentActive();
            currentMino.deactivating = false;
            currentMino.deactivateCounter = 0;
            applyBlocks(currentMino, state.currentBlocks());
        }

        if (nextMino != null) {
            applyBlocks(nextMino, state.nextBlocks());
        }

        staticBlocks.clear();
        for (BlockState blockState : state.staticBlocks()) {
            Block block = new Block(blockState.toColor());
            block.x = blockState.x();
            block.y = blockState.y();
            staticBlocks.add(block);
        }
    }

    /**
     * Aggiorna le coordinate dei blocchi di un tetramino a partire da uno snapshot.
     *
     * @param mino tetramino da aggiornare
     * @param states informazioni serializzate sui blocchi
     */
    private void applyBlocks(Mino mino, List<BlockState> states) {
        if (mino == null || states == null) {
            return;
        }

        for (int i = 0; i < mino.b.length && i < states.size(); i++) {
            BlockState state = states.get(i);
            Block block = mino.b[i];
            block.x = state.x();
            block.y = state.y();
            block.c = state.toColor();
        }
    }
}
