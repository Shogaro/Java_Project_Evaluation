package fr.lucas.wator_project.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * La mer : une grille torique (sans bord) dont chaque case est vide ou contient un seul animal.
 * C'est elle qui garde la grille et les positions des animaux cohérentes, et qui fait jouer un tour.
 * Elle ne demande jamais à un animal de quelle espèce il est pour décider : elle lui dit d'agir.
 */
public final class Ocean {
    private final int rows;
    private final int columns;
    private final Animal[][] cells;
    private final Random random;

    Ocean(int rows, int columns, Random random) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("La mer doit avoir au moins une case");
        }
        this.rows = rows;
        this.columns = columns;
        this.cells = new Animal[rows][columns];
        this.random = random;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getCellCount() {
        return rows * columns;
    }

    /** Tous les animaux vivants, dans une liste non modifiable. */
    public List<Animal> getAnimals() {
        return positions().map(this::animalAt).flatMap(Optional::stream).toList();
    }

    /** Toutes les cases de la mer, ligne par ligne. */
    Stream<Position> positions() {
        return IntStream.range(0, rows).boxed()
                .flatMap(row -> IntStream.range(0, columns).mapToObj(column -> new Position(row, column)));
    }

    Optional<Animal> animalAt(Position position) {
        return Optional.ofNullable(cells[position.row()][position.column()]);
    }

    boolean isEmpty(Position position) {
        return animalAt(position).isEmpty();
    }

    /** Les quatre voisines d'une case ; on passe d'un bord au bord opposé (mer torique). */
    List<Position> neighbors(Position position) {
        return Arrays.stream(Direction.values())
                .map(direction -> new Position(
                        Math.floorMod(position.row() + direction.getRowOffset(), rows),
                        Math.floorMod(position.column() + direction.getColumnOffset(), columns)))
                .distinct()
                .toList();
    }

    /** Une voisine qui vérifie la condition, choisie au hasard, ou rien si aucune ne convient. */
    Optional<Position> randomNeighbor(Position position, Predicate<Position> condition) {
        List<Position> candidates = neighbors(position).stream().filter(condition).toList();
        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(candidates.get(random.nextInt(candidates.size())));
    }

    /** Place un animal sur sa case, qui doit être vide. */
    void add(Animal animal) {
        Position position = animal.getPosition();
        requireEmpty(position);
        cells[position.row()][position.column()] = animal;
    }

    /** Déplace un animal vers une case vide. */
    void move(Animal animal, Position destination) {
        requireEmpty(destination);
        Position origin = animal.getPosition();
        cells[origin.row()][origin.column()] = null;
        cells[destination.row()][destination.column()] = animal;
        animal.relocate(destination);
    }

    /** Retire un animal de la mer (mangé ou mort de faim) : sa case devient vide. */
    void remove(Animal animal) {
        Position position = animal.getPosition();
        cells[position.row()][position.column()] = null;
        animal.die();
    }

    private void requireEmpty(Position position) {
        if (!isEmpty(position)) {
            throw new IllegalStateException("Deux animaux ne peuvent pas partager la case " + position);
        }
    }

    /** Remplit la mer au hasard : une proportion de thons, puis une proportion de requins. */
    void populate(double tunaRatio, double sharkRatio) {
        List<Position> free = new ArrayList<>(positions().filter(this::isEmpty).toList());
        Collections.shuffle(free, random);
        int tunas = (int) Math.round(tunaRatio * getCellCount());
        int sharks = (int) Math.round(sharkRatio * getCellCount());
        free.subList(0, tunas).forEach(position -> add(new Tuna(position)));
        free.subList(tunas, tunas + sharks).forEach(position -> add(new Shark(position)));
    }

    /**
     * Un tour : chaque animal présent au début du tour agit une fois, dans un ordre tiré au hasard.
     * Un animal mangé avant son tour n'agit pas ; un nouveau-né attend le tour suivant.
     */
    void playTurn() {
        List<Animal> order = new ArrayList<>(getAnimals());
        Collections.shuffle(order, random);
        for (Animal animal : order) {
            if (animal.isAlive()) {
                animal.act(this);
            }
        }
    }

    /** Compte les animaux de chaque espèce et les cases vides. */
    Census census(int turn) {
        EnumMap<Species, Integer> populations = getAnimals().stream()
                .collect(Collectors.groupingBy(Animal::getSpecies, () -> new EnumMap<>(Species.class),
                        Collectors.summingInt(animal -> 1)));
        int emptyCells = (int) positions().filter(this::isEmpty).count();
        return new Census(turn, populations, emptyCells);
    }
}
