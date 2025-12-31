package it.pajc.main;

/**
 * Rappresenta un giocatore con le informazioni principali utilizzate dal gioco.
 */
public class Player {

    private final String name;
    private int score;
    private int linesCleared;
    private int level;

    /**
     * Crea un nuovo giocatore inizializzando il livello a 1.
     *
     * @param name nome visualizzato del giocatore
     */
    public Player(String name) {
        this.name = (name != null && !name.trim().isEmpty()) ? name.trim() : "Player";
        this.level = 1;
    }

    /**
     * @return il nome del giocatore.
     */
    public String getName() {
        return name;
    }

    /**
     * @return il punteggio corrente.
     */
    public int getScore() {
        return score;
    }

    /**
     * Aggiorna il punteggio assicurando che non diventi negativo.
     *
     * @param score nuovo punteggio
     */
    public void setScore(int score) {
        this.score = Math.max(0, score);
    }

    /**
     * @return il numero di linee eliminate complessivamente.
     */
    public int getLinesCleared() {
        return linesCleared;
    }

    /**
     * Aggiorna il contatore di linee eliminate garantendo che non sia negativo.
     *
     * @param linesCleared nuovo totale di linee eliminate
     */
    public void setLinesCleared(int linesCleared) {
        this.linesCleared = Math.max(0, linesCleared);
    }

    /**
     * @return il livello attuale del giocatore.
     */
    public int getLevel() {
        return level;
    }

    /**
     * Aggiorna il livello assicurando un minimo di 1.
     *
     * @param level nuovo livello
     */
    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    /**
     * Incrementa il punteggio se il valore indicato  positivo.
     *
     * @param amount incremento da applicare
     */
    public void addScore(int amount) {
        if (amount > 0) {
            score += amount;
        }
    }

    /**
     * Incrementa il numero di linee eliminate se il valore indicato  positivo.
     *
     * @param count numero di linee aggiuntive
     */
    public void addClearedLines(int count) {
        if (count > 0) {
            linesCleared += count;
        }
    }

    /**
     * Avanza il livello del giocatore di un'unit.
     */
    public void levelUp() {
        level++;
    }

    /**
     * Ripristina punteggio, linee e livello ai valori iniziali.
     */
    public void resetProgress() {
        score = 0;
        linesCleared = 0;
        level = 1;
    }
}