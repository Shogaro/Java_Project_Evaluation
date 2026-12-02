package fr.lucas.wator_project.model;

/** Les coordonnées d'une case de la mer. Immuable : un animal qui bouge reçoit une nouvelle position. */
public record Position(int row, int column) {
}
