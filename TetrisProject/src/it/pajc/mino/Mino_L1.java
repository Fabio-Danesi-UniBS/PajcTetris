package it.pajc.mino;

import java.awt.Color;
import it.pajc.main.PlayManager;

/**
 * {@link Mino} che rappresenta la forma L orientata verso destra.
 */
public class Mino_L1 extends Mino{

	/**
     * Crea il mino impostando il colore arancione.
     *
     * @param pm gestore della partita da associare al mino
     */
	public Mino_L1(PlayManager pm) {
		super(pm, pm.getKh());
		create(Color.orange);
	}
	
	/**
     * Posiziona i blocchi della forma nella configurazione iniziale a L.
     *
     * @param x coordinata orizzontale di riferimento
     * @param y coordinata verticale di riferimento
     */
	public void setXY(int x, int y) {

		//	° 		b[1]
		//	° 		b[0]
		//	° °		b[2] b[3]
		
		b[0].x = x;
		b[0].y = y;
		
		b[1].x = b[0].x;
		b[1].y = b[0].y - Block.SIZE;
		
		b[2].x = b[0].x;
		b[2].y = b[0].y + Block.SIZE;
		
		b[3].x = b[0].x + Block.SIZE;
		b[3].y = b[0].y + Block.SIZE;
		
	}

	/**
     * Configura la forma per la prima direzione (colonna con coda a destra).
     */
	@Override
	public void getDirection1() {
		
		//	° 		b[1]
		//	° 		b[0]
		//	° °		b[2] b[3]
			
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
			
		tempB[1].x = b[0].x;
		tempB[1].y = b[0].y - Block.SIZE;
			
		tempB[2].x = b[0].x;
		tempB[2].y = b[0].y + Block.SIZE;
			
		tempB[3].x = b[0].x + Block.SIZE;
		tempB[3].y = b[0].y + Block.SIZE;

		updateXY(1);
		
	}

	/**
     * Configura la forma per la seconda direzione (base orizzontale rivolta verso l'alto).
     */
	@Override
	public void getDirection2() {
		
		//			
		//	° ° ° 	b[2] b[0] b[1]
		//	°		b[3]
				
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
				
		tempB[1].x = b[0].x + Block.SIZE;
		tempB[1].y = b[0].y;
				
		tempB[2].x = b[0].x - Block.SIZE;
		tempB[2].y = b[0].y;
				
		tempB[3].x = b[0].x - Block.SIZE;
		tempB[3].y = b[0].y + Block.SIZE;

		updateXY(2);
			
	}

	/**
     * Configura la forma per la terza direzione (colonna con coda a sinistra).
     */
	@Override
	public void getDirection3() {
		
		//	° °		b[3] b[2]
		//	  ° 		 b[0]
		//	  °			 b[1]
			
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
			
		tempB[1].x = b[0].x;
		tempB[1].y = b[0].y + Block.SIZE;
			
		tempB[2].x = b[0].x;
		tempB[2].y = b[0].y - Block.SIZE;
			
		tempB[3].x = b[0].x - Block.SIZE;
		tempB[3].y = b[0].y - Block.SIZE;

		updateXY(3);
		
	}

	/**
     * Configura la forma per la quarta direzione (base orizzontale rivolta verso il basso).
     */
	@Override
	public void getDirection4() {
		
		//		° 			  b[3]
		//	° ° °	b[1] b[0] b[2]
		//		 		 
		
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
		
		tempB[1].x = b[0].x - Block.SIZE;
		tempB[1].y = b[0].y;
		
		tempB[2].x = b[0].x + Block.SIZE;
		tempB[2].y = b[0].y;
		
		tempB[3].x = b[0].x + Block.SIZE;
		tempB[3].y = b[0].y - Block.SIZE;

		updateXY(4);
	
	}

}
