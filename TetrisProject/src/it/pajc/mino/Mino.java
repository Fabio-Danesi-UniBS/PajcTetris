package it.pajc.mino;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import it.pajc.controller.KeyHandler;
import it.pajc.main.PlayManager;

/**
 * Base astratta per tutti i {@link Mino} del gioco. Si occupa di gestire la logica
 * comune legata al movimento, alla rotazione e alla gestione delle collisioni dei blocchi
 * che compongono una forma di Tetris.
 */
public abstract class Mino {

	public Block b[] = new Block[4];
	public Block tempB[] = new Block[4];
	public int autoDropCounter = 0;
	public int direction = 1; //Ci sono 4 direzioni!
	
	public boolean leftCollision, rightCollision, bottomCollision;
	public boolean active = true;
	
	public boolean deactivating;
	public int deactivateCounter = 0;

	private KeyHandler key;
    public PlayManager pm;

    private static final int HORIZONTAL_INITIAL_DELAY = 6;
    private static final int HORIZONTAL_REPEAT_INTERVAL = 2;
    private static final int DOWN_REPEAT_INTERVAL = 1;

    private int leftHoldCounter;
    private int rightHoldCounter;
    private int downHoldCounter;
	
    /**
     * Crea un nuovo mino.
     *
     * @param playManager gestore della partita che fornisce il contesto di gioco
     * @param kh gestore dell'input da tastiera da utilizzare per i movimenti
     */
	public Mino(PlayManager playManager, KeyHandler kh) {
		this.pm = playManager;
		this.key = kh;

	}
	
	/**
     * Inizializza i blocchi che compongono il mino utilizzando il colore indicato.
     *
     * @param c colore da assegnare ai blocchi
     */
	public void create(Color c) {
		b[0] = new Block(c);
		b[1] = new Block(c);
		b[2] = new Block(c);
		b[3] = new Block(c);
		
		tempB[0] = new Block(c);
		tempB[1] = new Block(c);
		tempB[2] = new Block(c);
		tempB[3] = new Block(c);
	}
	
	/**
     * Posiziona inizialmente i blocchi del mino alle coordinate specificate.
     *
     * @param x coordinata X di riferimento
     * @param y coordinata Y di riferimento
     */
	public abstract void setXY(int x, int y);
	
	/**
     * Applica l'aggiornamento della posizione basato sui blocchi temporanei e sulla
     * direzione indicata, dopo aver verificato le collisioni.
     *
     * @param direction nuova direzione valida della forma
     */
	public void updateXY(int direction) {
		
		checkRotationCollision();
		
		if(leftCollision == false && rightCollision == false && bottomCollision == false && active == true) {
			
			this.direction = direction;
			
			b[0].x = tempB[0].x;
			b[0].y = tempB[0].y;
			
			b[1].x = tempB[1].x;
			b[1].y = tempB[1].y;
			
			b[2].x = tempB[2].x;
			b[2].y = tempB[2].y;
			
			b[3].x = tempB[3].x;
			b[3].y = tempB[3].y;
			
		}
		
	}
	
	/**
     * Calcola la disposizione del mino quando si trova nella prima direzione.
     */
	public abstract void getDirection1();
	
	/**
     * Calcola la disposizione del mino quando si trova nella seconda direzione.
     */
	public abstract void getDirection2();
	
	/**
     * Calcola la disposizione del mino quando si trova nella terza direzione.
     */
	public abstract void getDirection3();
	
	/**
     * Calcola la disposizione del mino quando si trova nella quarta direzione.
     */
	public abstract void getDirection4();
	
	/**
     * Verifica le collisioni del mino con le pareti laterali, il fondo e i blocchi statici
     * durante il movimento.
     */
	public void checkMovementCollision() {
		
		leftCollision=false;
		rightCollision=false;
		bottomCollision=false;
		
		checkStaticBlockCollision(b);
		
		//Left wall collision
		for(int i=0; i<b.length; i++) {
			if(b[i].x == pm.getLeft_x()) {
				leftCollision=true;
			}
		}
		
		//Right wall collision
		for(int i=0; i<b.length; i++) {
			if((b[i].x + Block.SIZE) == pm.getRight_x()) {
				rightCollision=true;
			}
		}
		
		//Bottom wall collision
		for(int i=0; i<b.length; i++) {
			if((b[i].y + Block.SIZE) == pm.getBottom_y()) {
				bottomCollision=true;
			}
		}
		
	}
	
	/**
     * Verifica le collisioni del mino durante una rotazione ipotetica utilizzando i blocchi
     * temporanei.
     */
	public void checkRotationCollision() {
		
		leftCollision=false;
		rightCollision=false;
		bottomCollision=false;
		
		checkStaticBlockCollision(tempB);
		
		//Left wall rotation collision
		for(int i=0; i<b.length; i++) {
			if(tempB[i].x < pm.getLeft_x()) {
				leftCollision=true;
			}
		}
		
		//Right wall rotation collision
		for(int i=0; i<b.length; i++) {
			if((tempB[i].x + Block.SIZE) > pm.getRight_x()) {
				rightCollision=true;
			}
		}
		
		//Bottom wall rotation collision
		for(int i=0; i<b.length; i++) {
			if((tempB[i].y + Block.SIZE) > pm.getBottom_y()) {
				bottomCollision=true;
			}
		}
		
	}
	
	/**
     * Controlla le collisioni con i blocchi statici nel campo di gioco.
     *
     * @param blocks i blocchi da testare contro quelli statici
     */
	private void checkStaticBlockCollision(Block[] blocks) {
		
		List<Block> staticBlocks = pm.getStaticBlocks();
		for (Block staticBlock : staticBlocks) {

			int targetX = staticBlock.x;
			int targetY = staticBlock.y;

			for (Block block : blocks) {

				if((block.y + Block.SIZE) == targetY && block.x == targetX) {
					
					bottomCollision = true;
					
				}
				
			}

			for (Block block : blocks) {

				if((block.x - Block.SIZE) == targetX && block.y == targetY) {
					
					leftCollision = true;
					
				}
				
			}

			for (Block block : blocks) {

				if((block.x + Block.SIZE) == targetX && block.y == targetY) {
					
					rightCollision = true;
					
				}
				
			}
		}
		
	}
	
	/**
     * Aggiorna lo stato del mino, gestendo input, caduta automatica e disattivazione.
     */
	public void update() {
		
		if(deactivating) {
			deactivating();
		}
		
		
		if(key.consumeUpPress()) {//Ruota il mino

            switch(direction) {
            case 1:
                    getDirection2();
                    break;
            case 2:
                    getDirection3();
                    break;
            case 3:
                    getDirection4();
                    break;
            case 4:
                    getDirection1();
                    break;
            }

    }

    checkMovementCollision();

    handleHorizontalMovement();
    handleDownMovement();

    if(bottomCollision) {

            deactivating = true;

    }else {

            autoDropCounter++;
            if(autoDropCounter == pm.dropInterval) {
            	if(wouldOverlapWithStatic(0, Block.SIZE)) {
                    bottomCollision = true;
                    deactivating = true;
            	} else {
                    moveBlocks(0, Block.SIZE);
            	}

                    autoDropCounter=0;

            }

    	}

	}

	/**
     * Gestisce il movimento orizzontale in base all'input del giocatore, applicando
     * la ripetizione quando i tasti vengono mantenuti premuti.
     */
	private void handleHorizontalMovement() {
		boolean leftActive = key.isLeftPressed();
		boolean rightActive = key.isRightPressed();

		if(leftActive && rightActive) {
            leftHoldCounter = 0;
            rightHoldCounter = 0;
            return;
		}

		if(leftActive && !leftCollision) {
			if(shouldTriggerHorizontalMove(leftHoldCounter) && !wouldOverlapWithStatic(-Block.SIZE, 0)) {
                    moveBlocks(-Block.SIZE, 0);
                    autoDropCounter = 0;
            }
            leftHoldCounter++;
		} else {
            leftHoldCounter = 0;
		}

		if(rightActive && !rightCollision) {
			if(shouldTriggerHorizontalMove(rightHoldCounter) && !wouldOverlapWithStatic(Block.SIZE, 0)) {
                    moveBlocks(Block.SIZE, 0);
                    autoDropCounter = 0;
            }
            rightHoldCounter++;
		} else {
            rightHoldCounter = 0;
		}
	}

	/**
     * Determina se è necessario effettuare un ulteriore spostamento orizzontale
     * in base al contatore di pressione del tasto.
     *
     * @param holdCounter numero di frame in cui il tasto è stato tenuto premuto
     * @return {@code true} se deve essere eseguito un nuovo movimento, {@code false} altrimenti
     */
	private boolean shouldTriggerHorizontalMove(int holdCounter) {
		if(holdCounter == 0) {
            return true;
		}
		if(holdCounter < HORIZONTAL_INITIAL_DELAY) {
            return false;
		}
		return (holdCounter - HORIZONTAL_INITIAL_DELAY) % HORIZONTAL_REPEAT_INTERVAL == 0;
	}

	/**
     * Gestisce il movimento verso il basso accelerato quando il giocatore preme il tasto
     * dedicato.
     */
	private void handleDownMovement() {
		if(key.isDownPressed() && !bottomCollision) {
            if(shouldTriggerDownMove(downHoldCounter)) {
            	if(wouldOverlapWithStatic(0, Block.SIZE)) {
                    bottomCollision = true;
                    deactivating = true;
            	} else {
                    moveBlocks(0, Block.SIZE);
                    autoDropCounter = 0;
            	}
            }
            downHoldCounter++;
		} else {
            downHoldCounter = 0;
		}
	}

	/**
     * Determina se è necessario effettuare un ulteriore spostamento verso il basso
     * in base al contatore di pressione del tasto.
     *
     * @param holdCounter numero di frame in cui il tasto è stato tenuto premuto
     * @return {@code true} se deve essere eseguito un nuovo movimento, {@code false} altrimenti
     */
	private boolean shouldTriggerDownMove(int holdCounter) {
		if(holdCounter == 0) {
            return true;
		}
		return holdCounter % DOWN_REPEAT_INTERVAL == 0;
	}

	/**
	 * Verifica se il mino pu spostarsi della quantit indicata senza collidere con blocchi statici.
	 *
	 * @param deltaX spostamento orizzontale previsto
	 * @param deltaY spostamento verticale previsto
	 * @return {@code true} se lo spostamento  possibile, {@code false} in caso di sovrapposizione
	 */
	public boolean canMoveBy(int deltaX, int deltaY) {
		if(!active) {
			return false;
		}
		return !wouldOverlapWithStatic(deltaX, deltaY);
	}

	/**
	 * Controlla se lo spostamento proposto porterebbe uno dei blocchi del mino a sovrapporsi
	 * a un blocco gi presente nella griglia.
	 *
	 * @param deltaX spostamento orizzontale ipotizzato
	 * @param deltaY spostamento verticale ipotizzato
	 * @return {@code true} se avverrebbe una sovrapposizione, {@code false} altrimenti
	 */
	private boolean wouldOverlapWithStatic(int deltaX, int deltaY) {
		for(Block block : b) {
			int targetX = block.x + deltaX;
			int targetY = block.y + deltaY;

			for(Block staticBlock : pm.staticBlocks) {
				if(targetX == staticBlock.x && targetY == staticBlock.y) {
					return true;
				}
			}
		}

		return false;
	}
	
	/**
     * Applica uno spostamento uniforme a tutti i blocchi del mino.
     *
     * @param deltaX spostamento orizzontale
     * @param deltaY spostamento verticale
     */
	private void moveBlocks(int deltaX, int deltaY) {
		for(Block block : b) {
            block.x += deltaX;
            block.y += deltaY;
		}
	}

	/**
     * Gestisce la fase di disattivazione che si verifica quando il mino non può più
     * muoversi verso il basso.
     */
	public void deactivating() {

		deactivateCounter++;
		
		if(deactivateCounter == 30) {
			deactivateCounter = 0;
			checkMovementCollision();
			if(bottomCollision) {
				active = false;
			}
			
		}
		
	}
	
	/**
     * Disegna i blocchi del mino sul contesto grafico fornito.
     *
     * @param g2 contesto grafico su cui effettuare il rendering
     */
	public void draw(Graphics2D g2) {
		
		int margin = 2;
		
		g2.setColor(b[0].c);
		
		g2.fillRect(b[0].x + margin, b[0].y + margin, Block.SIZE - (margin*2), Block.SIZE - (margin*2));
		g2.fillRect(b[1].x + margin, b[1].y + margin, Block.SIZE - (margin*2), Block.SIZE - (margin*2));
		g2.fillRect(b[2].x + margin, b[2].y + margin, Block.SIZE - (margin*2), Block.SIZE - (margin*2));
		g2.fillRect(b[3].x + margin, b[3].y + margin, Block.SIZE - (margin*2), Block.SIZE - (margin*2));
		
	}
}
