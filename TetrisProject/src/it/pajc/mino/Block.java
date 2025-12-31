package it.pajc.mino;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Rappresenta un singolo blocco quadrato che compone un {@link Mino}.
 */
public class Block extends Rectangle{

	public int x, y;
	public static final int SIZE = 30;
	public Color c;
	
	/**
     * Crea un blocco del colore specificato.
     *
     * @param c colore da applicare al blocco
     */
	public Block(Color c) {
		this.c = c;
	}
	
	/**
     * Disegna il blocco sul contesto grafico fornito.
     *
     * @param g contesto grafico su cui disegnare il blocco
     */
	public void draw(Graphics g) {
		
		int margin = 2;
		
		g.setColor(c);
		g.fillRect(x + margin, y + margin, SIZE - (margin * 2), SIZE - (margin * 2));
	}
}
