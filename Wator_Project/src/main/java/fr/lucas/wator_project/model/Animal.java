package fr.lucas.wator_project.model;

/**
 * Ce que tous les animaux ont en commun : une position, un compteur de reproduction,
 * et le déroulement d'un tour (méthode {@link #act}), dont les sous-classes précisent les étapes.
 * Un animal ne sait pas se dessiner : la vue lit seulement sa position et son espèce.
 */
public abstract class Animal {
    private Position position;
    private int turnsSinceBreeding;
    private boolean alive = true;

    Animal(Position position) {
        this.position = position;
    }

    public final Position getPosition() {
        return position;
    }

    public abstract Species getSpecies();

    /** Un tour de cet animal : se déplacer, se reproduire s'il a bougé et que c'est le moment, puis finir son tour. */
    final void act(Ocean ocean) {
        turnsSinceBreeding++;
        Position origin = position;
        boolean moved = move(ocean);
        if (moved && turnsSinceBreeding >= breedingPeriod()) {
            ocean.add(newborn(origin));
            turnsSinceBreeding = 0;
        }
        endTurn(ocean);
    }

    /** Déplace l'animal selon les règles de son espèce. Renvoie {@code true} s'il a changé de case. */
    abstract boolean move(Ocean ocean);

    /** Nombre de tours entre deux reproductions. */
    abstract int breedingPeriod();

    /** Le petit que cet animal laisse derrière lui. */
    abstract Animal newborn(Position position);

    /** Ce qui se passe à la fin du tour ; par défaut, rien. */
    void endTurn(Ocean ocean) {
    }

    /** Va sur une case voisine vide choisie au hasard, s'il y en a une. */
    final boolean moveToRandomEmptyNeighbor(Ocean ocean) {
        return ocean.randomNeighbor(position, ocean::isEmpty)
                .map(destination -> {
                    ocean.move(this, destination);
                    return true;
                })
                .orElse(false);
    }

    /** Va sur une case voisine occupée par une proie choisie au hasard, et la mange. */
    final boolean huntRandomPrey(Ocean ocean) {
        return ocean.randomNeighbor(position, cell -> ocean.animalAt(cell).filter(this::canEat).isPresent())
                .map(destination -> {
                    ocean.animalAt(destination).ifPresent(ocean::remove);
                    ocean.move(this, destination);
                    return true;
                })
                .orElse(false);
    }

    final boolean canEat(Animal other) {
        return getSpecies().eats(other.getSpecies());
    }

    final boolean isAlive() {
        return alive;
    }

    /** Appelé uniquement par {@link Ocean}, qui garde la grille et les positions cohérentes. */
    final void relocate(Position newPosition) {
        position = newPosition;
    }

    /** Appelé uniquement par {@link Ocean} quand l'animal quitte la mer (mangé ou mort de faim). */
    final void die() {
        alive = false;
    }
}
