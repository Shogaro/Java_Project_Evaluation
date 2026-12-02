package fr.lucas.wator_project.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SharkTest {
    private final Ocean ocean = new Ocean(5, 5, new Random(3));

    private int count(Species species) {
        return ocean.census(0).population(species);
    }

    @Test
    void aSharkPrefersEatingANeighboringTuna() {
        Shark shark = new Shark(new Position(2, 2));
        Tuna tuna = new Tuna(new Position(2, 3));
        ocean.add(shark);
        ocean.add(tuna);

        shark.act(ocean);

        assertEquals(new Position(2, 3), shark.getPosition());
        assertFalse(tuna.isAlive());
        assertEquals(0, count(Species.TUNA));
    }

    @Test
    void aSharkLeavingByTheTopEdgeReappearsAtTheBottom() {
        Shark shark = new Shark(new Position(0, 2));
        ocean.add(shark);
        ocean.add(new Tuna(new Position(4, 2)));

        shark.act(ocean);

        assertEquals(new Position(4, 2), shark.getPosition());
    }

    @Test
    void withoutTunaASharkMovesToAnEmptyNeighbor() {
        Position start = new Position(2, 2);
        Shark shark = new Shark(start);
        ocean.add(shark);

        shark.act(ocean);

        assertTrue(ocean.neighbors(start).contains(shark.getPosition()));
    }

    @Test
    void aSharkDiesAfterThreeTurnsWithoutFood() {
        Shark shark = new Shark(new Position(2, 2));
        ocean.add(shark);

        shark.act(ocean);
        shark.act(ocean);
        assertTrue(shark.isAlive());

        shark.act(ocean);
        assertFalse(shark.isAlive());
        assertEquals(0, count(Species.SHARK));
    }

    @Test
    void eatingResetsHunger() {
        Shark shark = new Shark(new Position(2, 2));
        ocean.add(shark);
        shark.act(ocean);
        shark.act(ocean);

        feed(shark);
        shark.act(ocean);
        shark.act(ocean);
        shark.act(ocean);

        assertTrue(shark.isAlive(), "a mangé il y a 2 tours");
        shark.act(ocean);
        assertFalse(shark.isAlive(), "n'a rien mangé depuis 3 tours");
    }

    @Test
    void aWellFedSharkBreedsEveryTenTurns() {
        Shark shark = new Shark(new Position(2, 2));
        ocean.add(shark);

        for (int turn = 1; turn <= 9; turn++) {
            feed(shark);
            shark.act(ocean);
        }
        assertEquals(1, count(Species.SHARK));

        feed(shark);
        Position left = shark.getPosition();
        shark.act(ocean);
        assertEquals(2, count(Species.SHARK));
        assertEquals(Species.SHARK, ocean.animalAt(left).orElseThrow().getSpecies());
    }

    /** Place un thon sur une case voisine vide du requin. */
    private void feed(Shark shark) {
        Position food = ocean.neighbors(shark.getPosition()).stream().filter(ocean::isEmpty).findFirst().orElseThrow();
        ocean.add(new Tuna(food));
    }
}
