package fr.lucas.wator_project.view;

import fr.lucas.wator_project.model.Species;
import javafx.scene.paint.Color;

import java.util.Map;

/** Le choix des couleurs et des noms affichés : c'est la vue, et non le modèle, qui sait à quoi ressemble une espèce. */
final class Palette {
    private static final Color WATER = Color.rgb(8, 24, 72);
    private static final Color PANEL = Color.rgb(18, 18, 26);
    private static final Color TEXT = Color.WHITE;
    private static final Map<Species, Color> COLORS = Map.of(Species.TUNA, Color.LIMEGREEN, Species.SHARK, Color.RED);
    private static final Map<Species, String> NAMES = Map.of(Species.TUNA, "Thons", Species.SHARK, "Requins");

    private Palette() {
    }

    static Color water() {
        return WATER;
    }

    static Color panel() {
        return PANEL;
    }

    static Color text() {
        return TEXT;
    }

    static Color colorOf(Species species) {
        return COLORS.get(species);
    }

    static String nameOf(Species species) {
        return NAMES.get(species);
    }
}
