package it.pajc.mino;

import java.awt.Color;
import it.pajc.main.PlayManager;

/**
 * {@link Mino} che rappresenta la forma a Z orientata verso sinistra.
 */
public class Mino_Z1 extends Mino{
	
	/**
     * Crea il mino a Z impostando il colore rosso.
     *
     * @param pm gestore della partita da associare al mino
     */
	public Mino_Z1(PlayManager pm) {
		super(pm, pm.getKh());
		create(Color.red);
	}

	/**
     * Posiziona i blocchi della forma Z nella configurazione iniziale.
     *
     * @param x coordinata orizzontale di riferimento
     * @param y coordinata verticale di riferimento
     */
	@Override
	public void setXY(int x, int y) {
		
		//	°		b[3]
		//	° °		b[2] b[0]
		//	  °		     b[1]
		
		b[0].x = x;
		b[0].y = y;
			
		b[1].x = b[0].x;
		b[1].y = b[0].y - Block.SIZE;
			
		b[2].x = b[0].x - Block.SIZE;
		b[2].y = b[0].y;
			
		b[3].x = b[0].x - Block.SIZE;
		b[3].y = b[0].y + Block.SIZE;
		
	}

	/**
     * Configura la forma per la prima direzione (orientamento verticale).
     */
	@Override
	public void getDirection1() {
		
		//	°		b[3]
		//	° °		b[2] b[0]
		//	  °		     b[1]
			
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
				
		tempB[1].x = b[0].x;
		tempB[1].y = b[0].y - Block.SIZE;
				
		tempB[2].x = b[0].x - Block.SIZE;
		tempB[2].y = b[0].y;
				
		tempB[3].x = b[0].x - Block.SIZE;
		tempB[3].y = b[0].y + Block.SIZE;
		
		updateXY(1);
		
	}

	/**
     * Configura la forma per la seconda direzione (orientamento orizzontale).
     */
	@Override
	public void getDirection2() {

		//	  °	°		b[0] b[1]
		//	° °	   b[3] b[2]
			
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
				
		tempB[1].x = b[0].x + Block.SIZE;
		tempB[1].y = b[0].y;
				
		tempB[2].x = b[0].x;
		tempB[2].y = b[0].y - Block.SIZE;
				
		tempB[3].x = b[0].x - Block.SIZE;
		tempB[3].y = b[0].y - Block.SIZE;
		
		updateXY(2);
	}

	/**
     * Identica alla prima direzione (forma verticale).
     */
	@Override
	public void getDirection3() {
		
		getDirection1();
		
	}

	/**
     * Identica alla seconda direzione (forma orizzontale).
     */
	@Override
	public void getDirection4() {
		
		getDirection2();
		
	}

}
