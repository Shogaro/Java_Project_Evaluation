package fr.lucas.wator_project.model;

import java.util.List;

/**
 * Animal de test : il bouge comme un thon, se reproduit selon la période donnée, et note chacune de ses actions
 * dans un journal partagé. Sert à vérifier que chaque animal agit exactement une fois par tour.
 */
final class CountingAnimal extends Animal {
    private final List<CountingAnimal> journal;
    private final int breedingPeriod;
    private int actions;

    CountingAnimal(Position position, List<CountingAnimal> journal, int breedingPeriod) {
        super(position);
        this.journal = journal;
        this.breedingPeriod = breedingPeriod;
    }

    int getActions() {
        return actions;
    }

    @Override
    public Species getSpecies() {
        return Species.TUNA;
    }

    @Override
    boolean move(Ocean ocean) {
        actions++;
        journal.add(this);
        return moveToRandomEmptyNeighbor(ocean);
    }

    @Override
    int breedingPeriod() {
        return breedingPeriod;
    }

    @Override
    Animal newborn(Position position) {
        return new CountingAnimal(position, journal, breedingPeriod);
    }
}
