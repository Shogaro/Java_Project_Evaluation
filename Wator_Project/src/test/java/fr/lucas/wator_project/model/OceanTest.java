package fr.lucas.wator_project.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OceanTest {
    private final Ocean ocean = new Ocean(4, 5, new Random(1));

    @Test
    void aCellHasFourNeighbors() {
        List<Position> neighbors = ocean.neighbors(new Position(2, 2));

        assertEquals(4, neighbors.size());
        assertTrue(neighbors.containsAll(List.of(
                new Position(1, 2), new Position(3, 2), new Position(2, 1), new Position(2, 3))));
    }

    @Test
    void theOceanHasNoBorder() {
        List<Position> cornerNeighbors = ocean.neighbors(new Position(0, 0));

        assertTrue(cornerNeighbors.contains(new Position(3, 0)), "au-dessus de la première ligne : la dernière");
        assertTrue(cornerNeighbors.contains(new Position(0, 4)), "à gauche de la première colonne : la dernière");

        List<Position> oppositeCornerNeighbors = ocean.neighbors(new Position(3, 4));
        assertTrue(oppositeCornerNeighbors.contains(new Position(0, 4)), "sous la dernière ligne : la première");
        assertTrue(oppositeCornerNeighbors.contains(new Position(3, 0)), "à droite de la dernière colonne : la première");
    }

    @Test
    void twoAnimalsCannotShareACell() {
        Position position = new Position(1, 1);
        ocean.add(new Tuna(position));

        assertThrows(IllegalStateException.class, () -> ocean.add(new Shark(position)));
    }

    @Test
    void anAnimalCannotMoveOntoAnOccupiedCell() {
        Tuna mover = new Tuna(new Position(1, 1));
        ocean.add(mover);
        ocean.add(new Tuna(new Position(1, 2)));

        assertThrows(IllegalStateException.class, () -> ocean.move(mover, new Position(1, 2)));
    }

    @Test
    void aRemovedAnimalLeavesAnEmptyCell() {
        Tuna tuna = new Tuna(new Position(1, 1));
        ocean.add(tuna);

        ocean.remove(tuna);

        assertTrue(ocean.isEmpty(new Position(1, 1)));
        assertFalse(tuna.isAlive());
    }

    @Test
    void theCensusCountsEachSpeciesAndEmptyCells() {
        ocean.add(new Tuna(new Position(0, 0)));
        ocean.add(new Tuna(new Position(0, 1)));
        ocean.add(new Shark(new Position(3, 4)));

        Census census = ocean.census(7);

        assertEquals(7, census.turn());
        assertEquals(2, census.population(Species.TUNA));
        assertEquals(1, census.population(Species.SHARK));
        assertEquals(17, census.emptyCells());
        assertEquals(ocean.getCellCount(), census.cellCount());
    }
}
