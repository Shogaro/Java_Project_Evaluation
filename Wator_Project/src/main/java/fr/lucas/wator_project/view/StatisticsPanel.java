package fr.lucas.wator_project.view;

import fr.lucas.wator_project.model.Census;
import fr.lucas.wator_project.model.Simulation;
import fr.lucas.wator_project.model.Species;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Le panneau de droite : numéro du tour, effectifs, cases vides, et la courbe des populations. */
final class StatisticsPanel {
    private static final double PADDING = 24;
    private static final double SPACING = 12;
    private static final double CHART_HEIGHT = 420;
    private static final Font TITLE_FONT = Font.font(28);
    private static final Font TEXT_FONT = Font.font(18);
    private static final Font SMALL_FONT = Font.font(12);

    private final VBox root = new VBox(SPACING);
    private final Label turnLabel = label(Palette.text());
    private final Label emptyLabel = label(Palette.text());
    private final Map<Species, Label> populationLabels = new EnumMap<>(Species.class);
    private final Canvas chart;

    StatisticsPanel(double width, double height) {
        root.setPrefSize(width, height);
        root.setPadding(new Insets(PADDING));
        root.setBackground(new Background(new BackgroundFill(Palette.panel(), null, null)));

        Label title = label(Palette.text());
        title.setFont(TITLE_FONT);
        title.setText("Wa-Tor");
        root.getChildren().addAll(title, turnLabel);
        for (Species species : Species.values()) {
            Label populationLabel = label(Palette.colorOf(species));
            populationLabels.put(species, populationLabel);
            root.getChildren().add(populationLabel);
        }
        chart = new Canvas(width - 2 * PADDING, CHART_HEIGHT);
        Label help = label(Palette.text());
        help.setFont(SMALL_FONT);
        help.setText("Espace : pause / reprise    Échap : quitter");
        root.getChildren().addAll(emptyLabel, chart, help);
    }

    Node getNode() {
        return root;
    }

    void update(Simulation simulation) {
        Census census = simulation.getCensus();
        turnLabel.setText("Tour : " + census.turn() + (simulation.isPaused() ? "   (pause)" : ""));
        populationLabels.forEach((species, populationLabel) ->
                populationLabel.setText(Palette.nameOf(species) + " : " + census.population(species)));
        emptyLabel.setText("Cases vides : " + census.emptyCells());
        drawChart(simulation.getHistory(), simulation.getHistoryCapacity());
    }

    /** Une courbe par espèce sur les derniers tours ; l'axe vertical va de 0 au plus grand effectif affiché. */
    private void drawChart(List<Census> history, int capacity) {
        GraphicsContext gc = chart.getGraphicsContext2D();
        double width = chart.getWidth();
        double height = chart.getHeight();
        gc.setFill(Palette.water());
        gc.fillRect(0, 0, width, height);

        int max = history.stream()
                .flatMap(census -> Arrays.stream(Species.values()).map(census::population))
                .max(Integer::compare)
                .filter(value -> value > 0)
                .orElse(1);
        double xStep = width / (capacity - 1);
        for (Species species : Species.values()) {
            double[] xs = new double[history.size()];
            double[] ys = new double[history.size()];
            for (int i = 0; i < history.size(); i++) {
                xs[i] = i * xStep;
                ys[i] = height - height * history.get(i).population(species) / max;
            }
            gc.setStroke(Palette.colorOf(species));
            gc.setLineWidth(2);
            gc.strokePolyline(xs, ys, history.size());
        }
        gc.setFill(Palette.text());
        gc.setFont(SMALL_FONT);
        gc.fillText("max " + max, 4, 14);
        gc.fillText(capacity + " derniers tours", 4, height - 6);
    }

    private static Label label(Color color) {
        Label label = new Label();
        label.setFont(TEXT_FONT);
        label.setTextFill(color);
        return label;
    }
}
