package it.pajc.view;

import it.pajc.main.PlayManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import it.pajc.mino.Block;

/**
 * Responsabile del rendering del campo da gioco e delle informazioni
 * dell'interfaccia utente.
 */
public class GameRenderer {

    private final PlayManager playManager;

    public GameRenderer(PlayManager playManager) {
        this.playManager = playManager;
    }

    /**
     * Disegna l'interfaccia di gioco e lo stato corrente sul contesto grafico fornito.
     *
     * @param g2 contesto grafico su cui effettuare il rendering
     */
    public void render(Graphics2D g2) {
        g2.setColor(Color.white);
        g2.setStroke(new BasicStroke(4f));
        int left = playManager.getLeft_x();
        int top = playManager.getTop_y();
        int right = playManager.getRight_x();
        int bottom = playManager.getBottom_y();
        int fieldWidth = playManager.getPlayfieldWidth();
        int fieldHeight = playManager.getPlayfieldHeight();

        g2.drawRect(left - 4, top - 4, fieldWidth + 8, fieldHeight + 8);

        int x = right + 50;
        int y = bottom - 200;

        g2.drawRect(x, y, 200, 200);
        g2.setFont(new Font("Arial", Font.PLAIN, 30));
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.drawString("NEXT", x + 60, y + 60);

        g2.drawRect(x, top, 250, 300);
        x += 40;
        y = top + 70;
        g2.drawString(playManager.getPlayer().getName(), x, y);
        y += 70;
        g2.drawString("Level: " + playManager.getPlayer().getLevel(), x, y);
        y += 70;
        g2.drawString("Lines: " + playManager.getPlayer().getLinesCleared(), x, y);
        y += 70;
        g2.drawString("Score: " + playManager.getPlayer().getScore(), x, y);

        if (playManager.getCurrentMino() != null) {
            playManager.getCurrentMino().draw(g2);
        }

        if (playManager.getNextMino() != null) {
            playManager.getNextMino().draw(g2);
        }

        for (Block block : playManager.getStaticBlocks()) {
            block.draw(g2);
        }

        if (playManager.isLineClearEffectActive()) {
            g2.setColor(Color.red);
            for (Integer row : playManager.getLineClearRows()) {
                g2.fillRect(left, row, fieldWidth, Block.SIZE);
            }
            playManager.advanceLineClearEffect();
        }

        g2.setColor(Color.white);
        g2.setFont(g2.getFont().deriveFont(50f));

        if (playManager.isGameOver()) {
            x = left + 25;
            y = top + 320;
            g2.drawString("GAME OVER", x, y);
        } else if (playManager.getKh().isPausePressed()) {
            x = left + 70;
            y = top + 320;
            g2.drawString("PAUSED", x, y);
        }
    }
}