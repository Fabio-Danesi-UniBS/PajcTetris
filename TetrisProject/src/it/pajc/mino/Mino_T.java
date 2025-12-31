package it.pajc.mino;

import java.awt.Color;
import it.pajc.main.PlayManager;

/**
 * Implementazione del {@link Mino} a forma di T, caratterizzata da quattro rotazioni.
 */
public class Mino_T extends Mino{

	/**
     * Crea il mino a T impostando il colore magenta.
     *
     * @param pm gestore della partita da associare al mino
     */
	public Mino_T(PlayManager pm) {
		super(pm, pm.getKh());
		create(Color.magenta);
	}
	
	/**
     * Posiziona i blocchi della forma a T nella configurazione di partenza.
     *
     * @param x coordinata orizzontale di riferimento
     * @param y coordinata verticale di riferimento
     */
	@Override
	public void setXY(int x, int y) {

		//	  ° 			 b[1]
		//	° ° °		b[2] b[0] b[3]
			
		b[0].x = x;
		b[0].y = y;
			
		b[1].x = b[0].x;
		b[1].y = b[0].y - Block.SIZE;
			
		b[2].x = b[0].x - Block.SIZE;
		b[2].y = b[0].y;
			
		b[3].x = b[0].x + Block.SIZE;
		b[3].y = b[0].y;
		
	}

	/**
     * Configura i blocchi per la prima direzione (orientamento standard) della T.
     */
	@Override
	public void getDirection1() {

		//	  ° 			 b[1]
		//	° ° °		b[2] b[0] b[3]
				
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
				
		tempB[1].x = b[0].x;
		tempB[1].y = b[0].y - Block.SIZE;
				
		tempB[2].x = b[0].x - Block.SIZE;
		tempB[2].y = b[0].y;
				
		tempB[3].x = b[0].x + Block.SIZE;
		tempB[3].y = b[0].y;
				
		updateXY(1);
		
	}

	/**
     * Configura i blocchi per la seconda direzione (rotazione di 90°) della T.
     */
	@Override
	public void getDirection2() {

		//	  ° 			 b[2]
		//	  ° °			 b[0] b[1]
		//	  °				 b[3]
		
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
		
		tempB[1].x = b[0].x + Block.SIZE;
		tempB[1].y = b[0].y;
		
		tempB[2].x = b[0].x;
		tempB[2].y = b[0].y - Block.SIZE;
		
		tempB[3].x = b[0].x;
		tempB[3].y = b[0].y + Block.SIZE;
		
		updateXY(2);
		
	}

	/**
     * Configura i blocchi per la terza direzione (rotazione di 180°) della T.
     */
	@Override
	public void getDirection3() {
			
		//	° ° °		b[3] b[0] b[2]
		//	  ° 			 b[1]
					
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
					
		tempB[1].x = b[0].x;
		tempB[1].y = b[0].y + Block.SIZE;
					
		tempB[2].x = b[0].x + Block.SIZE;
		tempB[2].y = b[0].y;
					
		tempB[3].x = b[0].x - Block.SIZE;
		tempB[3].y = b[0].y;
					
		updateXY(3);
		
	}

	/**
     * Configura i blocchi per la quarta direzione (rotazione di 270°) della T.
     */
	@Override
	public void getDirection4() {

		//	  ° 			 b[3]
		//	° °			b[1] b[0]
		//	  °				 b[2]
		
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
		
		tempB[1].x = b[0].x - Block.SIZE;
		tempB[1].y = b[0].y;
		
		tempB[2].x = b[0].x;
		tempB[2].y = b[0].y + Block.SIZE;
		
		tempB[3].x = b[0].x;
		tempB[3].y = b[0].y - Block.SIZE;
		
		updateXY(4);
		
	}

}
