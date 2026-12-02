package fr.lucas.wator_project.model;

import java.util.Set;

/**
 * Les espèces de Wa-Tor et la chaîne alimentaire : chaque espèce déclare ce qu'elle mange.
 * Sert d'étiquette pour compter les populations (et, côté vue, pour choisir une couleur),
 * sans jamais tester la classe d'un animal.
 */
public enum Species {
    TUNA,
    SHARK(TUNA);

    private final Set<Species> preys;

    Species(Species... preys) {
        this.preys = Set.of(preys);
    }

    boolean eats(Species other) {
        return preys.contains(other);
    }
}
