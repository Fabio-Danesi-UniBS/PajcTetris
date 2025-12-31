package it.pajc.mino;

import java.awt.Color;
import it.pajc.main.*;

/**
 * {@link Mino} che rappresenta la forma a barra composta da quattro blocchi allineati.
 */
public class Mino_Bar extends Mino{

	/**
     * Crea il mino a barra impostando il colore ciano.
     *
     * @param pm gestore della partita da associare al mino
     */
	public Mino_Bar(PlayManager pm) {
		super(pm, pm.getKh());
		create(Color.cyan);
	}
	
	/**
     * Posiziona i blocchi della barra nella configurazione iniziale orizzontale.
     *
     * @param x coordinata orizzontale di riferimento
     * @param y coordinata verticale di riferimento
     */
	@Override
	public void setXY(int x, int y) {
		
		// ° ° ° °		b[1] b[0] b[2] b[3]
		
		b[0].x = x;
		b[0].y = y;
			
		b[1].x = b[0].x - Block.SIZE;
		b[1].y = b[0].y;
			
		b[2].x = b[0].x + Block.SIZE;
		b[2].y = b[0].y;
			
		b[3].x = b[0].x + Block.SIZE*2;
		b[3].y = b[0].y;
		
	}

	/**
     * Imposta la disposizione corrispondente alla direzione orizzontale della barra.
     */
	@Override
	public void getDirection1() {
		
		// ° ° ° °		b[1] b[0] b[2] b[3]
		
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
			
		tempB[1].x = b[0].x - Block.SIZE;
		tempB[1].y = b[0].y;
			
		tempB[2].x = b[0].x + Block.SIZE;
		tempB[2].y = b[0].y;
			
		tempB[3].x = b[0].x + Block.SIZE*2;
		tempB[3].y = b[0].y;
		
		updateXY(1);
		
	}

	/**
     * Imposta la disposizione corrispondente alla direzione verticale della barra.
     */
	@Override
	public void getDirection2() {

		// °	b[3]
		// °	b[2]
		// °	b[0]
		// °	b[1]
		
		tempB[0].x = b[0].x;
		tempB[0].y = b[0].y;
			
		tempB[1].x = b[0].x;
		tempB[1].y = b[0].y - Block.SIZE;
			
		tempB[2].x = b[0].x;
		tempB[2].y = b[0].y + Block.SIZE;
			
		tempB[3].x = b[0].x;
		tempB[3].y = b[0].y + Block.SIZE*2;
		
		updateXY(2);
		
	}

	/**
     * Equivale alla direzione orizzontale (stessa configurazione della direzione 1).
     */
	@Override
	public void getDirection3() {

		getDirection1();
		
	}

	/**
     * Equivale alla direzione verticale (stessa configurazione della direzione 2).
     */
	@Override
	public void getDirection4() {

		getDirection2();
		
	}

}
