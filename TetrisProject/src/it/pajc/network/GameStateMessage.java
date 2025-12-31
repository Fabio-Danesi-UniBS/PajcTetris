package it.pajc.network;

import it.pajc.main.PlayManager;
import it.pajc.mino.Block;
import it.pajc.mino.Mino;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;

/**
 * Rappresenta uno snapshot completo dello stato di gioco di un giocatore.
 * Lo snapshot viene serializzato in una stringa per essere inviato tramite rete
 * e deserializzato dal client remoto per replicare fedelmente il campo di gioco.
 * Il record incapsula tutti i dati necessari per trasferire lo stato in modo
 * compatto al client remoto.
 */
public record GameStateMessage(
        int score,
        int linesCleared,
        int level,
        boolean paused,
        boolean gameOver,
        boolean currentActive,
        List<BlockState> currentBlocks,
        List<BlockState> nextBlocks,
        List<BlockState> staticBlocks) {

    private static final String SECTION_SEPARATOR = "|";
    private static final String BLOCK_SEPARATOR = ";";
    private static final String ATTRIBUTE_SEPARATOR = ":";

    /**
     * Costruisce un {@link GameStateMessage} partendo dallo stato mantenuto dal
     * {@link PlayManager} locale.
     *
     * @param pm il gestore della partita da cui estrarre lo stato corrente
     * @return il messaggio pronto per la serializzazione
     * @throws IllegalArgumentException se il {@code PlayManager} fornito è nullo
     */
    public static GameStateMessage fromPlayManager(PlayManager pm) {
        if (pm == null) {
            throw new IllegalArgumentException("PlayManager nullo");
        }

        return new GameStateMessage(
                pm.getPlayer().getScore(),
                pm.getPlayer().getLinesCleared(),
                pm.getPlayer().getLevel(),
                pm.getKh().isPausePressed(),

                pm.isGameOver(),
                pm.getCurrentMino() != null && pm.getCurrentMino().active,
                extractBlocks(pm.getCurrentMino()),
                extractBlocks(pm.getNextMino()),
                extractBlocks(pm.getStaticBlocks()));
    }

    /**
     * Estrae l'elenco di blocchi appartenenti ad un {@link Mino} attivo.
     *
     * @param mino la figura da convertire
     * @return lista immutabile dei blocchi componenti oppure vuota se il mino è
     *         nullo
     */
    private static List<BlockState> extractBlocks(Mino mino) {
        if (mino == null) {
            return Collections.emptyList();
        }
        return extractBlocks(Arrays.asList(mino.b));
    }

    /**
     * Converte una lista di {@link Block} in rappresentazioni serializzabili.
     *
     * @param blocks i blocchi da convertire
     * @return lista immutabile dei blocchi convertiti, oppure vuota se la lista
     *         è nulla o priva di elementi
     */
    private static List<BlockState> extractBlocks(List<Block> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return Collections.emptyList();
        }
        List<BlockState> result = new ArrayList<>(blocks.size());
        for (Block block : blocks) {
            if (block == null) {
                continue;
            }
            result.add(new BlockState(block.x, block.y, block.c != null ? block.c.getRGB() : Color.BLACK.getRGB()));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Serializza lo stato di gioco in una stringa compatta, pronta per essere
     * trasmessa al client remoto.
     *
     * @return rappresentazione testuale dello stato corrente
     */
    public String serialize() {
        StringBuilder builder = new StringBuilder();
        builder.append(score).append(',')
                .append(linesCleared).append(',')
                .append(level).append(',')
                .append(paused ? 1 : 0).append(',')
                .append(gameOver ? 1 : 0).append(',')
                .append(currentActive ? 1 : 0);

        builder.append(SECTION_SEPARATOR).append(serializeBlocks(currentBlocks));
        builder.append(SECTION_SEPARATOR).append(serializeBlocks(nextBlocks));
        builder.append(SECTION_SEPARATOR).append(serializeBlocks(staticBlocks));

        return builder.toString();
    }

    /**
     * Serializza l'elenco di blocchi sfruttando separatori personalizzati.
     *
     * @param blocks l'elenco dei blocchi da convertire
     * @return rappresentazione testuale dell'elenco o un segnaposto se vuoto
     */
    private static String serializeBlocks(List<BlockState> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return "-";
        }
        StringJoiner joiner = new StringJoiner(BLOCK_SEPARATOR);
        for (BlockState block : blocks) {
            joiner.add(block.x() + ATTRIBUTE_SEPARATOR + block.y() + ATTRIBUTE_SEPARATOR + block.rgb());
        }
        return joiner.toString();
    }

    /**
     * Ricostruisce un messaggio di stato a partire dalla rappresentazione
     * testuale ricevuta via rete.
     *
     * @param payload la stringa serializzata ricevuta dal server
     * @return il messaggio deserializzato oppure {@code null} se il payload non
     *         è valido
     */
    public static GameStateMessage deserialize(String payload) {
        if (payload == null || payload.isEmpty()) {
            return null;
        }

        String[] sections = payload.split("\\|", -1);
        if (sections.length < 4) {
            return null;
        }

        String[] header = sections[0].split(",", -1);
        if (header.length < 6) {
            return null;
        }

        try {
            int score = Integer.parseInt(header[0]);
            int lines = Integer.parseInt(header[1]);
            int level = Integer.parseInt(header[2]);
            boolean paused = parseBoolean(header[3]);
            boolean gameOver = parseBoolean(header[4]);
            boolean currentActive = parseBoolean(header[5]);

            List<BlockState> current = parseBlocks(sections[1]);
            List<BlockState> next = parseBlocks(sections[2]);
            List<BlockState> statics = parseBlocks(sections[3]);

            return new GameStateMessage(score, lines, level, paused, gameOver, currentActive, current, next, statics);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Converte una stringa in un booleano compatibile con il formato di
     * serializzazione ("0" è falso, qualsiasi altro valore è vero).
     */
    private static boolean parseBoolean(String value) {
        return value != null && !value.isEmpty() && !value.equals("0");
    }

    /**
     * Deserializza una sezione di blocchi in {@link BlockState}.
     *
     * @param section la sezione della stringa serializzata relativa ai blocchi
     * @return elenco immutabile di blocchi oppure lista vuota se la sezione è
     *         assente o non valida
     */
    private static List<BlockState> parseBlocks(String section) {
        if (section == null || section.isEmpty() || section.equals("-")) {
            return Collections.emptyList();
        }

        String[] entries = section.split(BLOCK_SEPARATOR);
        List<BlockState> result = new ArrayList<>(entries.length);
        for (String entry : entries) {
            String[] attributes = entry.split(ATTRIBUTE_SEPARATOR);
            if (attributes.length != 3) {
                continue;
            }
            try {
                int x = Integer.parseInt(attributes[0]);
                int y = Integer.parseInt(attributes[1]);
                int rgb = Integer.parseInt(attributes[2]);
                result.add(new BlockState(x, y, rgb));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    /**
     * Stato immutabile di un singolo blocco del campo di gioco.
     */
    public record BlockState(int x, int y, int rgb) {
    	
    	/**
         * Converte il valore RGB serializzato in un {@link Color} utilizzabile
         * direttamente dalla logica di rendering.
         */
        public Color toColor() {
            return new Color(rgb, true);
        }
    }
}