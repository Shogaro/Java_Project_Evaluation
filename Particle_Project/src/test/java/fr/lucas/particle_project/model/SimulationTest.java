package fr.lucas.particle_project.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationTest {
    private static final double WIDTH = 800;
    private static final double HEIGHT = 600;
    private static final double DT = 1.0 / 60;
    private static final double EPSILON = 1e-9;

    @Test
    void particlesStayOnScreenAndCountDoesNotChangeAfter1000Steps() {
        Simulation simulation = Simulation.withRandomParticles(WIDTH, HEIGHT, new Random(42));
        int initialCount = simulation.getParticles().size();

        for (int i = 0; i < 1000; i++) {
            simulation.step(DT);
        }

        assertEquals(150, initialCount);
        assertEquals(initialCount, simulation.getParticles().size());
        double radius = Particle.getRadius();
        for (Particle p : simulation.getParticles()) {
            assertTrue(p.getX() >= radius && p.getX() <= WIDTH - radius, "x hors de l'écran : " + p.getX());
            assertTrue(p.getY() >= radius && p.getY() <= HEIGHT - radius, "y hors de l'écran : " + p.getY());
        }
    }

    @Test
    void headOnCollisionSwapsVelocities() {
        Particle left = new Particle(100, 100, 100, 0, 255, 0, 0);
        Particle right = new Particle(140, 100, -40, 0, 0, 0, 255);
        Simulation simulation = new Simulation(WIDTH, HEIGHT, List.of(left, right), Border.bounce());

        // Elles se rapprochent de 140 px/s : au bout de 0,2 s elles se sont touchées.
        for (int i = 0; i < 12; i++) {
            simulation.step(DT);
        }

        assertEquals(-40, left.getVx(), EPSILON);
        assertEquals(0, left.getVy(), EPSILON);
        assertEquals(100, right.getVx(), EPSILON);
        assertEquals(0, right.getVy(), EPSILON);
    }

    @Test
    void sumOfSquaredSpeedsStaysConstant() {
        Simulation simulation = Simulation.withRandomParticles(WIDTH, HEIGHT, new Random(7));
        double before = simulation.totalSpeedSquared();

        for (int i = 0; i < 1000; i++) {
            simulation.step(DT);
        }

        assertEquals(before, simulation.totalSpeedSquared(), before * EPSILON);
    }

    @Test
    void particlesStartAtFreePlacesWith150PixelsPerSecond() {
        Simulation simulation = Simulation.withRandomParticles(WIDTH, HEIGHT, new Random(3));
        List<Particle> particles = simulation.getParticles();
        double expectedSpeedSquared = ParticleCreation.getSpeed() * ParticleCreation.getSpeed();

        for (int i = 0; i < particles.size(); i++) {
            assertEquals(expectedSpeedSquared, particles.get(i).speedSquared(), 1e-6);
            for (int j = i + 1; j < particles.size(); j++) {
                assertFalse(particles.get(i).touches(particles.get(j)), "particules " + i + " et " + j + " se touchent");
            }
        }
    }

    @Test
    void nothingMovesWhilePaused() {
        Particle particle = new Particle(100, 100, 150, 0, 0, 255, 0);
        Simulation simulation = new Simulation(WIDTH, HEIGHT, List.of(particle), Border.bounce());

        simulation.togglePause();
        simulation.step(DT);
        assertEquals(100, particle.getX(), EPSILON);

        simulation.togglePause();
        simulation.step(DT);
        assertEquals(100 + 150 * DT, particle.getX(), EPSILON);
    }

    @Test
    void particleBouncesOnTheRightBorder() {
        Particle particle = new Particle(WIDTH - Particle.getRadius() - 1, 100, 150, 0, 0, 0, 0);
        Simulation simulation = new Simulation(WIDTH, HEIGHT, List.of(particle), Border.bounce());

        simulation.step(DT);

        assertEquals(-150, particle.getVx(), EPSILON);
        assertTrue(particle.getX() <= WIDTH - Particle.getRadius());
    }

    @Test
    void wrapBorderKeepsVelocityAndReappearsOnTheOtherSide() {
        Particle particle = new Particle(WIDTH - 1, 100, 150, 0, 0, 0, 0);
        Simulation simulation = new Simulation(WIDTH, HEIGHT, List.of(particle), Border.wrap());

        simulation.step(DT);

        assertEquals(150, particle.getVx(), EPSILON);
        assertEquals(150 * DT - 1, particle.getX(), 1e-6);
    }
}
