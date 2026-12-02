package fr.lucas.wator_project.model;

/** Un thon : il nage vers une case vide au hasard et se reproduit tous les 3 tours. */
final class Tuna extends Animal {
    private static final int BREEDING_PERIOD = 3;

    Tuna(Position position) {
        super(position);
    }

    @Override
    public Species getSpecies() {
        return Species.TUNA;
    }

    @Override
    boolean move(Ocean ocean) {
        return moveToRandomEmptyNeighbor(ocean);
    }

    @Override
    int breedingPeriod() {
        return BREEDING_PERIOD;
    }

    @Override
    Animal newborn(Position position) {
        return new Tuna(position);
    }
}
