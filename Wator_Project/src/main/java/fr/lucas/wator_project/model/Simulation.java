package fr.lucas.wator_project.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * La simulation : la mer, le numéro du tour, le rythme (10 tours par seconde), la pause
 * et l'historique des 300 derniers relevés. La vue l'appelle à chaque image avec le temps écoulé.
 */
public final class Simulation {
    private static final double INITIAL_TUNA_RATIO = 0.30;
    private static final double INITIAL_SHARK_RATIO = 0.03;
    private static final int TURNS_PER_SECOND = 10;
    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final long NANOS_PER_TURN = NANOS_PER_SECOND / TURNS_PER_SECOND;
    private static final int HISTORY_LENGTH = 300;

    private final Ocean ocean;
    private final Deque<Census> history = new ArrayDeque<>();
    private int turn;
    private boolean paused;
    private long pendingNanos;

    Simulation(Ocean ocean) {
        this.ocean = ocean;
        record();
    }

    /** Une mer de la taille donnée, peuplée avec les proportions du sujet. */
    public static Simulation withSubjectValues(int rows, int columns, Random random) {
        return populated(rows, columns, INITIAL_TUNA_RATIO, INITIAL_SHARK_RATIO, random);
    }

    static Simulation populated(int rows, int columns, double tunaRatio, double sharkRatio, Random random) {
        Ocean ocean = new Ocean(rows, columns, random);
        ocean.populate(tunaRatio, sharkRatio);
        return new Simulation(ocean);
    }

    /**
     * Fait avancer le temps. Joue un tour dès qu'un dixième de seconde s'est accumulé,
     * au plus un tour par appel (après un gel de la fenêtre, on ne rattrape pas le retard).
     * Renvoie {@code true} si un tour a été joué.
     */
    public boolean update(long elapsedNanos) {
        if (paused) {
            return false;
        }
        pendingNanos += Math.min(elapsedNanos, NANOS_PER_TURN);
        if (pendingNanos < NANOS_PER_TURN) {
            return false;
        }
        pendingNanos -= NANOS_PER_TURN;
        playTurn();
        return true;
    }

    void playTurn() {
        ocean.playTurn();
        turn++;
        record();
    }

    private void record() {
        history.addLast(ocean.census(turn));
        if (history.size() > HISTORY_LENGTH) {
            history.removeFirst();
        }
    }

    public void togglePause() {
        paused = !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    /** Le nombre de tours que l'historique peut contenir (300). */
    public int getHistoryCapacity() {
        return HISTORY_LENGTH;
    }

    public Ocean getOcean() {
        return ocean;
    }

    /** Le relevé du dernier tour joué. */
    public Census getCensus() {
        return history.getLast();
    }

    /** Les relevés des derniers tours (300 au plus), du plus ancien au plus récent. */
    public List<Census> getHistory() {
        return List.copyOf(history);
    }
}
