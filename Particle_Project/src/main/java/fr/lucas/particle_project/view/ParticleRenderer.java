package fr.lucas.particle_project.view;

import fr.lucas.particle_project.model.Particle;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

/** Dessine les particules sur un Canvas : on efface tout et on redessine à chaque image. */
final class ParticleRenderer {
    private static final Color BACKGROUND = Color.rgb(12, 12, 20);

    private final Canvas canvas;

    ParticleRenderer(double width, double height) {
        this.canvas = new Canvas(width, height);
    }

    Canvas getCanvas() {
        return canvas;
    }

    void draw(List<Particle> particles) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double radius = Particle.getRadius();
        for (Particle p : particles) {
            gc.setFill(Color.rgb(p.getR(), p.getG(), p.getB()));
            gc.fillOval(p.getX() - radius, p.getY() - radius, 2 * radius, 2 * radius);
        }
    }
}
