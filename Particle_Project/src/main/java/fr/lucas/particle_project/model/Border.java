package fr.lucas.particle_project.model;

/**
 * Comportement d'une particule qui atteint un bord de l'écran.
 * C'est une interface fonctionnelle : chaque comportement est fourni sous forme de lambda
 * (ici une référence de méthode).
 */
@FunctionalInterface
public interface Border {

    /** Applique le comportement à une particule dans un rectangle {@code width} x {@code height}. */
    void apply(Particle particle, double width, double height);

    /** La particule rebondit sur le bord (comportement choisi pour l'application). */
    static Border bounce() {
        return Particle::bounceInside;
    }

    /** La particule réapparaît du côté opposé, avec la même vitesse. */
    static Border wrap() {
        return Particle::wrapAround;
    }
}
