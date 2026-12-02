package fr.lucas.wator_project.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.function.ToIntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Les critères de validation du sujet, vérifiés sur des simulations complètes (graines fixes : résultats reproductibles). */
class SimulationTest {
    private static final long NANOS_PER_FRAME = 16_666_667L;

    @Test
    void atStartThirtyPercentTunasAndThreePercentSharks() {
        Simulation simulation = Simulation.withSubjectValues(100, 100, new Random(1));

        Census census = simulation.getCensus();
        assertEquals(0, census.turn());
        assertEquals(3000, census.population(Species.TUNA));
        assertEquals(300, census.population(Species.SHARK));
        assertEquals(6700, census.emptyCells());
    }

    @Test
    void neverTwoAnimalsInTheSameCell() {
        Simulation simulation = Simulation.withSubjectValues(40, 60, new Random(2));

        for (int turn = 0; turn < 200; turn++) {
            simulation.playTurn();
            Ocean ocean = simulation.getOcean();
            List<Animal> animals = ocean.getAnimals();
            assertEquals(animals.size(), new HashSet<>(animals.stream().map(Animal::getPosition).toList()).size());
            animals.forEach(animal -> assertSame(animal, ocean.animalAt(animal.getPosition()).orElseThrow(),
                    "la grille et la position de l'animal doivent concorder"));
        }
    }

    @Test
    void everyAnimalActsExactlyOncePerTurnAndNewbornsWait() {
        Ocean ocean = new Ocean(10, 10, new Random(3));
        List<CountingAnimal> journal = new ArrayList<>();
        List<CountingAnimal> founders = new ArrayList<>();
        for (int column = 0; column < 10; column++) {
            CountingAnimal animal = new CountingAnimal(new Position(column, column), journal, 1);
            founders.add(animal);
            ocean.add(animal);
        }

        ocean.playTurn();

        assertEquals(founders.size(), journal.size(), "une action par animal présent au début du tour");
        founders.forEach(animal -> assertEquals(1, animal.getActions()));
        assertEquals(20, ocean.getAnimals().size(), "chaque animal a laissé un petit");
        assertTrue(founders.containsAll(journal), "un nouveau-né n'agit pas pendant le tour de sa naissance");
    }

    @Test
    void theOrderOfActionIsDrawnAgainEachTurn() {
        Ocean ocean = new Ocean(10, 10, new Random(4));
        List<CountingAnimal> journal = new ArrayList<>();
        for (int column = 0; column < 10; column++) {
            ocean.add(new CountingAnimal(new Position(0, column), journal, Integer.MAX_VALUE));
        }

        ocean.playTurn();
        List<CountingAnimal> firstOrder = List.copyOf(journal);
        journal.clear();
        ocean.playTurn();

        assertEquals(new HashSet<>(firstOrder), new HashSet<>(journal), "les mêmes animaux agissent");
        assertNotEquals(firstOrder, journal, "mais pas dans le même ordre");
    }

    @Test
    void withoutSharksTunasEventuallyFillTheOcean() {
        Simulation simulation = Simulation.populated(20, 30, 0.30, 0, new Random(5));

        int turns = 0;
        while (simulation.getCensus().emptyCells() > 0 && turns < 1000) {
            simulation.playTurn();
            turns++;
        }

        assertEquals(600, simulation.getCensus().population(Species.TUNA));
        simulation.playTurn();
        assertEquals(600, simulation.getCensus().population(Species.TUNA), "la mer reste pleine");
    }

    @Test
    void withoutTunasAllSharksAreGoneAfterThreeTurns() {
        Simulation simulation = Simulation.populated(50, 50, 0, 0.03, new Random(6));
        assertEquals(75, simulation.getCensus().population(Species.SHARK));

        simulation.playTurn();
        simulation.playTurn();
        assertEquals(75, simulation.getCensus().population(Species.SHARK), "encore vivants après 2 tours");

        simulation.playTurn();
        assertEquals(0, simulation.getCensus().population(Species.SHARK));
        assertEquals(2500, simulation.getCensus().emptyCells());
    }

    @Test
    void tunasPlusSharksPlusEmptyCellsIsAlwaysTheNumberOfCells() {
        Simulation simulation = Simulation.withSubjectValues(40, 60, new Random(7));

        for (int turn = 0; turn < 300; turn++) {
            Census census = simulation.getCensus();
            assertEquals(2400, census.population(Species.TUNA) + census.population(Species.SHARK) + census.emptyCells());
            simulation.playTurn();
        }
    }

    @Test
    void withTheSubjectValuesBothPopulationsRiseAndFallInTurn() {
        Simulation simulation = Simulation.withSubjectValues(80, 120, new Random(8));
        List<Census> censuses = new ArrayList<>();
        for (int turn = 0; turn < 400; turn++) {
            simulation.playTurn();
            censuses.add(simulation.getCensus());
        }

        List<Integer> tunaPeaks = peaks(censuses, census -> census.population(Species.TUNA));
        List<Integer> sharkPeaks = peaks(censuses, census -> census.population(Species.SHARK));

        assertTrue(tunaPeaks.size() >= 2, "les thons montent et descendent plusieurs fois : " + tunaPeaks);
        assertTrue(sharkPeaks.size() >= 2, "les requins aussi : " + sharkPeaks);
        for (int i = 0; i + 1 < tunaPeaks.size(); i++) {
            int from = tunaPeaks.get(i);
            int to = tunaPeaks.get(i + 1);
            assertTrue(sharkPeaks.stream().anyMatch(peak -> peak > from && peak < to),
                    "un pic de requins entre deux pics de thons : " + tunaPeaks + " / " + sharkPeaks);
        }
        censuses.forEach(census -> assertTrue(census.population(Species.TUNA) > 0 && census.population(Species.SHARK) > 0,
                "aucune espèce ne disparaît"));
    }

    /**
     * Les tours où la série atteint un sommet : un sommet n'est retenu que si la série remonte
     * d'au moins 20 % avant et redescend d'au moins 20 % après (on ignore ainsi les petites fluctuations).
     */
    private static List<Integer> peaks(List<Census> censuses, ToIntFunction<Census> value) {
        List<Integer> peaks = new ArrayList<>();
        double threshold = 0.20;
        boolean rising = true;
        int extremumIndex = 0;
        int extremum = value.applyAsInt(censuses.get(0));
        for (int i = 1; i < censuses.size(); i++) {
            int current = value.applyAsInt(censuses.get(i));
            if (rising) {
                if (current > extremum) {
                    extremum = current;
                    extremumIndex = i;
                } else if (current < extremum * (1 - threshold)) {
                    peaks.add(extremumIndex);
                    rising = false;
                    extremum = current;
                    extremumIndex = i;
                }
            } else if (current < extremum) {
                extremum = current;
                extremumIndex = i;
            } else if (current > extremum * (1 + threshold)) {
                rising = true;
                extremum = current;
                extremumIndex = i;
            }
        }
        return peaks;
    }

    @Test
    void tenTurnsPerSecond() {
        Simulation simulation = Simulation.withSubjectValues(20, 20, new Random(9));

        for (int frame = 0; frame < 60; frame++) {
            simulation.update(NANOS_PER_FRAME);
        }
        assertEquals(10, simulation.getCensus().turn());

        for (int frame = 0; frame < 60; frame++) {
            simulation.update(NANOS_PER_FRAME);
        }
        assertEquals(20, simulation.getCensus().turn());
    }

    @Test
    void aLongFreezeDoesNotPlayABurstOfTurns() {
        Simulation simulation = Simulation.withSubjectValues(20, 20, new Random(10));

        simulation.update(5_000_000_000L);
        simulation.update(NANOS_PER_FRAME);

        assertEquals(1, simulation.getCensus().turn());
    }

    @Test
    void pauseStopsTimeAndResumeRestartsIt() {
        Simulation simulation = Simulation.withSubjectValues(20, 20, new Random(11));

        simulation.togglePause();
        assertTrue(simulation.isPaused());
        for (int frame = 0; frame < 60; frame++) {
            assertFalse(simulation.update(NANOS_PER_FRAME));
        }
        assertEquals(0, simulation.getCensus().turn());

        simulation.togglePause();
        for (int frame = 0; frame < 60; frame++) {
            simulation.update(NANOS_PER_FRAME);
        }
        assertEquals(10, simulation.getCensus().turn());
    }

    @Test
    void theHistoryKeepsTheLast300Turns() {
        Simulation simulation = Simulation.withSubjectValues(20, 20, new Random(12));
        for (int turn = 0; turn < 350; turn++) {
            simulation.playTurn();
        }

        List<Census> history = simulation.getHistory();
        assertEquals(300, history.size());
        assertEquals(300, simulation.getHistoryCapacity());
        assertEquals(51, history.get(0).turn());
        assertEquals(350, history.get(299).turn());
        assertSame(simulation.getCensus(), history.get(299));
    }
}
