package fr.lucas.wator_project.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TunaTest {
    private final Ocean ocean = new Ocean(4, 4, new Random(2));

    private int tunas() {
        return ocean.census(0).population(Species.TUNA);
    }

    @Test
    void aTunaMovesToAnEmptyNeighbor() {
        Position start = new Position(1, 1);
        Tuna tuna = new Tuna(start);
        ocean.add(tuna);

        tuna.act(ocean);

        assertNotEquals(start, tuna.getPosition());
        assertTrue(ocean.neighbors(start).contains(tuna.getPosition()));
        assertTrue(ocean.isEmpty(start));
    }

    @Test
    void aSurroundedTunaStaysInPlace() {
        Position start = new Position(1, 1);
        Tuna tuna = new Tuna(start);
        ocean.add(tuna);
        ocean.neighbors(start).forEach(neighbor -> ocean.add(new Tuna(neighbor)));

        tuna.act(ocean);

        assertEquals(start, tuna.getPosition());
    }

    @Test
    void aTunaLeavingByTheLeftEdgeReappearsOnTheRight() {
        Tuna tuna = new Tuna(new Position(0, 0));
        ocean.add(tuna);
        ocean.add(new Tuna(new Position(1, 0)));
        ocean.add(new Tuna(new Position(0, 1)));
        ocean.add(new Tuna(new Position(3, 0)));

        tuna.act(ocean);

        assertEquals(new Position(0, 3), tuna.getPosition());
    }

    @Test
    void aTunaBreedsEveryThreeTurnsInTheCellItLeaves() {
        Tuna tuna = new Tuna(new Position(1, 1));
        ocean.add(tuna);

        tuna.act(ocean);
        tuna.act(ocean);
        assertEquals(1, tunas(), "pas de petit avant 3 tours");

        Position left = tuna.getPosition();
        tuna.act(ocean);
        assertEquals(2, tunas(), "un petit au 3e tour");
        assertEquals(Species.TUNA, ocean.animalAt(left).orElseThrow().getSpecies());

        tuna.act(ocean);
        tuna.act(ocean);
        assertEquals(2, tunas(), "le compteur repart de zéro après la reproduction");
        tuna.act(ocean);
        assertEquals(3, tunas());
    }

    @Test
    void aTunaThatCannotMoveDoesNotBreed() {
        Position start = new Position(1, 1);
        Tuna tuna = new Tuna(start);
        ocean.add(tuna);
        ocean.neighbors(start).forEach(neighbor -> ocean.add(new Tuna(neighbor)));
        int before = tunas();

        for (int turn = 0; turn < 5; turn++) {
            tuna.act(ocean);
        }

        assertEquals(before, tunas());
    }
}
