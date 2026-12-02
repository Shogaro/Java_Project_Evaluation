package fr.lucas.particle_project.model;

/**
 * Une particule : un disque qui a une position, une vitesse et une couleur.
 * Elle sait avancer, rebondir sur les bords et rebondir sur une autre particule,
 * mais elle ne sait pas se dessiner : c'est le rôle de la vue.
 */
public final class Particle {
    private static final double RADIUS = 8.0;

    private double x;
    private double y;
    private double vx;
    private double vy;
    private final int r;
    private final int g;
    private final int b;

    /**
     * @param x  abscisse du centre, en pixels
     * @param y  ordonnée du centre, en pixels
     * @param vx vitesse horizontale, en pixels par seconde
     * @param vy vitesse verticale, en pixels par seconde
     * @param r  composante rouge (0 à 255)
     * @param g  composante verte (0 à 255)
     * @param b  composante bleue (0 à 255)
     */
    public Particle(double x, double y, double vx, double vy, int r, int g, int b) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public static double getRadius() {
        return RADIUS;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public int getR() {
        return r;
    }

    public int getG() {
        return g;
    }

    public int getB() {
        return b;
    }

    /** Carré de la norme de la vitesse : vx² + vy². */
    public double speedSquared() {
        return vx * vx + vy * vy;
    }

    /** Vrai si les deux disques se touchent ou se chevauchent. */
    public boolean touches(Particle other) {
        double dx = other.x - x;
        double dy = other.y - y;
        double minDistance = 2 * RADIUS;
        return dx * dx + dy * dy < minDistance * minDistance;
    }

    /** Avance en ligne droite pendant {@code dt} secondes. */
    void move(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    /**
     * Choc élastique entre deux particules de même masse.
     * On échange les composantes des vitesses le long de la droite qui relie les centres ;
     * les composantes perpendiculaires ne changent pas. Cela conserve la quantité de mouvement
     * et l'énergie (donc la somme des carrés des vitesses).
     */
    void collideWith(Particle other) {
        double dx = other.x - x;
        double dy = other.y - y;
        double distance = Math.hypot(dx, dy);
        double minDistance = 2 * RADIUS;
        if (distance >= minDistance) {
            return;
        }

        // Direction de la droite qui relie les centres (choix arbitraire si les centres sont confondus).
        double nx = distance == 0 ? 1 : dx / distance;
        double ny = distance == 0 ? 0 : dy / distance;

        // On écarte les deux disques pour qu'ils ne restent pas collés : seule la position change.
        double overlap = (minDistance - distance) / 2;
        x -= nx * overlap;
        y -= ny * overlap;
        other.x += nx * overlap;
        other.y += ny * overlap;

        // Vitesse de rapprochement le long de cette droite. Si elles s'éloignent déjà, rien à faire.
        double approach = (vx - other.vx) * nx + (vy - other.vy) * ny;
        if (approach <= 0) {
            return;
        }
        vx -= approach * nx;
        vy -= approach * ny;
        other.vx += approach * nx;
        other.vy += approach * ny;
    }

    /** Rebondit sur les quatre bords d'un rectangle {@code width} x {@code height}. */
    void bounceInside(double width, double height) {
        if (x < RADIUS) {
            x = RADIUS;
            vx = Math.abs(vx);
        } else if (x > width - RADIUS) {
            x = width - RADIUS;
            vx = -Math.abs(vx);
        }
        if (y < RADIUS) {
            y = RADIUS;
            vy = Math.abs(vy);
        } else if (y > height - RADIUS) {
            y = height - RADIUS;
            vy = -Math.abs(vy);
        }
    }

    /** Réapparaît du côté opposé quand le centre sort du rectangle, sans changer de vitesse. */
    void wrapAround(double width, double height) {
        x = ((x % width) + width) % width;
        y = ((y % height) + height) % height;
    }
}
