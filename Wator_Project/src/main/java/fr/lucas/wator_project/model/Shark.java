package fr.lucas.wator_project.model;

/**
 * Un requin : il mange un thon voisin s'il y en a un, sinon il nage vers une case vide.
 * Il se reproduit tous les 10 tours et meurt de faim après 3 tours sans manger.
 */
final class Shark extends Animal {
    private static final int BREEDING_PERIOD = 10;
    private static final int STARVATION_PERIOD = 3;

    private int turnsWithoutFood;

    Shark(Position position) {
        super(position);
    }

    @Override
    public Species getSpecies() {
        return Species.SHARK;
    }

    @Override
    boolean move(Ocean ocean) {
        if (huntRandomPrey(ocean)) {
            turnsWithoutFood = 0;
            return true;
        }
        turnsWithoutFood++;
        return moveToRandomEmptyNeighbor(ocean);
    }

    @Override
    int breedingPeriod() {
        return BREEDING_PERIOD;
    }

    @Override
    Animal newborn(Position position) {
        return new Shark(position);
    }

    @Override
    void endTurn(Ocean ocean) {
        if (turnsWithoutFood >= STARVATION_PERIOD) {
            ocean.remove(this);
        }
    }
}
