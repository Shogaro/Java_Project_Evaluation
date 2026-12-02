package fr.lucas.particle_project.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrique des particules aléatoires : position libre, direction au hasard à vitesse fixe,
 * couleur au hasard. Tout le hasard du modèle est ici.
 */
public final class ParticleCreation {
    private static final double SPEED = 150.0;
    private static final int MAX_ATTEMPTS_PER_PARTICLE = 10_000;

    private final Random random;

    /** @param random source de hasard (on peut passer un {@code new Random(graine)} pour des tests reproductibles) */
    public ParticleCreation(Random random) {
        this.random = random;
    }

    public static double getSpeed() {
        return SPEED;
    }

    /**
     * Crée {@code count} particules dans un rectangle {@code width} x {@code height},
     * entièrement à l'intérieur et sans qu'aucune n'en touche une autre.
     *
     * @throws IllegalStateException s'il n'y a plus de place libre
     */
    public List<Particle> create(int count, double width, double height) {
        List<Particle> particles = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            particles.add(createAtFreePlace(particles, width, height));
        }
        return particles;
    }

    private Particle createAtFreePlace(List<Particle> existing, double width, double height) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_PARTICLE; attempt++) {
            Particle candidate = createRandom(width, height);
            if (existing.stream().noneMatch(candidate::touches)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Plus de place libre pour une nouvelle particule");
    }

    private Particle createRandom(double width, double height) {
        double radius = Particle.getRadius();
        double x = radius + random.nextDouble() * (width - 2 * radius);
        double y = radius + random.nextDouble() * (height - 2 * radius);

        double angle = random.nextDouble() * 2 * Math.PI;
        double vx = SPEED * Math.cos(angle);
        double vy = SPEED * Math.sin(angle);

        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);
        return new Particle(x, y, vx, vy, r, g, b);
    }
}
