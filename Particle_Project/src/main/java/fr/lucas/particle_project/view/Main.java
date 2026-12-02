package fr.lucas.particle_project.view;

import fr.lucas.particle_project.model.Simulation;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** Fenêtre plein écran : crée le modèle, l'anime à chaque image et transmet les touches. */
public class Main extends Application {
    private static final double NANOS_PER_SECOND = 1e9;

    @Override
    public void start(Stage stage) {
        Rectangle2D bounds = Screen.getPrimary().getBounds();
        Simulation simulation = Simulation.withRandomParticles(bounds.getWidth(), bounds.getHeight());
        ParticleRenderer renderer = new ParticleRenderer(bounds.getWidth(), bounds.getHeight());

        Scene scene = new Scene(new Pane(renderer.getCanvas()), Color.BLACK);
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                simulation.togglePause();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });

        new AnimationTimer() {
            private long previousNanos = -1;

            @Override
            public void handle(long nowNanos) {
                if (previousNanos >= 0) {
                    simulation.step((nowNanos - previousNanos) / NANOS_PER_SECOND);
                }
                previousNanos = nowNanos;
                renderer.draw(simulation.getParticles());
            }
        }.start();

        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
    }
}
