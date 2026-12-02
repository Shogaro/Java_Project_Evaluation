package fr.lucas.particle_project.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Le monde : un rectangle qui contient les particules et les fait évoluer pas à pas
 * (déplacement, collisions, bords). Il gère aussi la pause.
 */
public final class Simulation {
    private static final int PARTICLE_COUNT = 150;
    /** Pas de temps maximal : évite qu'une image très lente fasse traverser les particules. */
    private static final double MAX_STEP = 0.05;

    private final double width;
    private final double height;
    private final List<Particle> particles;
    private final Border border;
    private boolean paused;

    public Simulation(double width, double height, List<Particle> particles, Border border) {
        this.width = width;
        this.height = height;
        this.particles = new ArrayList<>(particles);
        this.border = border;
    }

    /** Simulation de l'application : 150 particules aléatoires qui rebondissent sur les bords. */
    public static Simulation withRandomParticles(double width, double height) {
        return withRandomParticles(width, height, new Random());
    }

    public static Simulation withRandomParticles(double width, double height, Random random) {
        List<Particle> particles = new ParticleCreation(random).create(PARTICLE_COUNT, width, height);
        return new Simulation(width, height, particles, Border.bounce());
    }

    /** Fait avancer le monde de {@code dt} secondes (rien ne bouge pendant la pause). */
    public void step(double dt) {
        if (paused) {
            return;
        }
        double clampedDt = Math.min(dt, MAX_STEP);
        particles.forEach(p -> p.move(clampedDt));
        resolveCollisions();
        particles.forEach(p -> border.apply(p, width, height));
    }

    private void resolveCollisions() {
        for (int i = 0; i < particles.size(); i++) {
            Particle first = particles.get(i);
            for (int j = i + 1; j < particles.size(); j++) {
                Particle second = particles.get(j);
                if (first.touches(second)) {
                    first.collideWith(second);
                }
            }
        }
    }

    public void togglePause() {
        paused = !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    /** Les particules, en lecture seule. */
    public List<Particle> getParticles() {
        return Collections.unmodifiableList(particles);
    }

    /** Somme des carrés des vitesses : elle doit rester constante si les rebonds sont justes. */
    public double totalSpeedSquared() {
        return particles.stream().mapToDouble(Particle::speedSquared).sum();
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
