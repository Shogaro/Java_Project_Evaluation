package fr.lucas.wator_project.model;

import java.util.Map;

/** Le relevé d'un tour : son numéro, le nombre d'animaux de chaque espèce et le nombre de cases vides. */
public record Census(int turn, Map<Species, Integer> populations, int emptyCells) {

    public Census {
        populations = Map.copyOf(populations);
    }

    public int population(Species species) {
        return populations.getOrDefault(species, 0);
    }

    /** Animaux de toutes les espèces + cases vides : doit toujours valoir le nombre de cases de la mer. */
    public int cellCount() {
        return emptyCells + populations.values().stream().mapToInt(Integer::intValue).sum();
    }
}
