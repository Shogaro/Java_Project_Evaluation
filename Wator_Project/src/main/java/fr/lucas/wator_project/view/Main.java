package fr.lucas.wator_project.view;

import fr.lucas.wator_project.model.Simulation;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Random;

/** Fenêtre plein écran : la mer à gauche, les statistiques à droite. Anime la simulation et transmet les touches. */
public class Main extends Application {
    private static final int CELL_SIZE = 10;
    private static final double MIN_PANEL_WIDTH = 360;

    private Simulation simulation;
    private OceanView oceanView;
    private StatisticsPanel statisticsPanel;

    @Override
    public void start(Stage stage) {
        Rectangle2D screen = Screen.getPrimary().getBounds();
        int columns = (int) ((screen.getWidth() - MIN_PANEL_WIDTH) / CELL_SIZE);
        int rows = (int) (screen.getHeight() / CELL_SIZE);
        simulation = Simulation.withSubjectValues(rows, columns, new Random());
        oceanView = new OceanView(rows, columns, CELL_SIZE);
        statisticsPanel = new StatisticsPanel(screen.getWidth() - columns * CELL_SIZE, screen.getHeight());

        Scene scene = new Scene(new HBox(oceanView.getCanvas(), statisticsPanel.getNode()), Palette.panel());
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                simulation.togglePause();
                refresh();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });

        new AnimationTimer() {
            private long previousNanos = -1;

            @Override
            public void handle(long nowNanos) {
                if (previousNanos >= 0 && simulation.update(nowNanos - previousNanos)) {
                    refresh();
                }
                previousNanos = nowNanos;
            }
        }.start();

        refresh();
        stage.setTitle("Wa-Tor");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
    }

    private void refresh() {
        oceanView.draw(simulation.getOcean().getAnimals());
        statisticsPanel.update(simulation);
    }
}
