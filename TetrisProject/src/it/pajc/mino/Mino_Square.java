package it.pajc.mino;

import java.awt.Color;
import it.pajc.main.PlayManager;

/**
 * {@link Mino} che rappresenta la forma quadrata, invariata durante le rotazioni.
 */
public class Mino_Square extends Mino{

	/**
     * Crea il mino quadrato impostando il colore giallo.
     *
     * @param pm gestore della partita da associare al mino
     */
	public Mino_Square(PlayManager pm) {
		super(pm, pm.getKh());
		create(Color.yellow);
	}
	
	/**
     * Posiziona i blocchi della forma quadrata nella configurazione di partenza.
     *
     * @param x coordinata orizzontale di riferimento
     * @param y coordinata verticale di riferimento
     */
	@Override
	public void setXY(int x, int y) {

		// ° °		b[1] b[3]
		// ° °		b[0] b[2]
		
		b[0].x = x;
		b[0].y = y;
			
		b[1].x = b[0].x;
		b[1].y = b[0].y + Block.SIZE;
			
		b[2].x = b[0].x + Block.SIZE;
		b[2].y = b[0].y;
			
		b[3].x = b[0].x + Block.SIZE;
		b[3].y = b[0].y + Block.SIZE;
		
	}

	/**
     * Il quadrato non cambia configurazione durante le rotazioni.
     */
	@Override
	public void getDirection1() {
		// TODO Auto-generated method stub
		
	}

	/**
     * Il quadrato non cambia configurazione durante le rotazioni.
     */
	@Override
	public void getDirection2() {
		// TODO Auto-generated method stub
		
	}

	/**
     * Il quadrato non cambia configurazione durante le rotazioni.
     */
	@Override
	public void getDirection3() {
		// TODO Auto-generated method stub
		
	}

	/**
     * Il quadrato non cambia configurazione durante le rotazioni.
     */
	@Override
	public void getDirection4() {
		// TODO Auto-generated method stub
		
	}

}
