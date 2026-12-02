package fr.lucas.wator_project.view;

import fr.lucas.wator_project.model.Animal;
import fr.lucas.wator_project.model.Position;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

/** Dessine la mer sur un Canvas : tout en bleu foncé, puis une case colorée par animal. */
final class OceanView {
    private final Canvas canvas;
    private final int cellSize;

    OceanView(int rows, int columns, int cellSize) {
        this.canvas = new Canvas(columns * cellSize, rows * cellSize);
        this.cellSize = cellSize;
    }

    Canvas getCanvas() {
        return canvas;
    }

    void draw(List<Animal> animals) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Palette.water());
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (Animal animal : animals) {
            Position position = animal.getPosition();
            gc.setFill(Palette.colorOf(animal.getSpecies()));
            gc.fillRect(position.column() * cellSize, position.row() * cellSize, cellSize, cellSize);
        }
    }
}
