# Projet Particules

150 particules colorées se déplacent en plein écran, rebondissent sur les bords et entre elles
(choc élastique, masses égales).

## Lancer

```bash
mvn javafx:run
```

- **Espace** : pause / reprise
- **Échap** : quitter

Les tests (critères de validation du sujet) se lancent avec `mvn test`.

## Comportement aux bords

**Choix : les particules rebondissent** sur les quatre bords, comme dans la vidéo.
Le comportement « réapparaître du côté opposé » est aussi écrit (`Border.wrap()`), mais il n'est pas
utilisé par l'application : c'est `Border.bounce()` qui est passé à la simulation.

## Classes

### Paquetage `model` (aucun import JavaFX)

| Classe | Rôle |
|---|---|
| `Particle` | Une particule : position, vitesse et couleur, et les règles de son mouvement (avancer, rebondir sur un bord, rebondir sur une autre particule). |
| `Border` | Interface fonctionnelle qui décrit ce qui arrive à une particule au bord de l'écran ; ses deux implémentations (rebond, réapparition) sont des références de méthode. |
| `ParticleCreation` | Fabrique les particules aléatoires : position libre, direction au hasard à 150 px/s, couleur au hasard. |
| `Simulation` | Le monde : contient les particules, les fait avancer d'un pas de temps (déplacement, collisions, bords) et gère la pause. |

### Paquetage `view` (JavaFX)

| Classe | Rôle |
|---|---|
| `Main` | Ouvre la fenêtre plein écran, crée la simulation, l'anime avec un `AnimationTimer` et transmet les touches. |
| `ParticleRenderer` | Dessine les particules sur un `Canvas` à partir de ce que le modèle expose. |

`Launcher` (paquetage racine) lance l'application JavaFX ; il permet aussi le lancement depuis l'IDE.

## Choix de conception

- **Séparation modèle / vue.** Le modèle ne connaît ni JavaFX ni la vue : il reçoit la taille de l'écran
  en paramètre et fonctionne sans fenêtre (c'est ce que font les tests). La vue lit le modèle et ne fait
  que dessiner et transmettre les événements.
- **Encapsulation.** Tous les attributs sont privés. La vue n'a accès qu'aux getters et à une liste
  non modifiable des particules ; les méthodes qui modifient une particule (`move`, `collideWith`,
  `bounceInside`…) ne sont visibles que dans le paquetage `model`.
- **Le hasard est isolé dans `ParticleCreation`.** `Particle` reçoit toutes ses valeurs dans son
  constructeur, ce qui permet aux tests de créer des particules précises (par exemple les vitesses
  (100, 0) et (−40, 0)). Le `Random` est passé en paramètre : avec une graine fixe, les tests sont reproductibles.
- **Choc élastique.** On échange les composantes des deux vitesses le long de la droite qui relie
  les centres ; les composantes perpendiculaires ne changent pas. La quantité de mouvement et la somme
  des carrés des vitesses sont conservées. Les deux disques sont aussi légèrement écartés pour ne pas
  rester collés (cela ne modifie que les positions, pas les vitesses).
- **Ordre d'un pas** : déplacement, puis collisions, puis bords. Traiter les bords en dernier garantit
  que les particules restent toujours dans l'écran.
- **Pas de temps limité** à 0,05 s : si une image arrive en retard, les particules ne traversent pas
  les autres ni les bords.
- **Collisions** : on compare toutes les paires (150 particules, soit environ 11 000 paires par image),
  ce qui reste rapide.
- **Dessin sur un `Canvas`** plutôt qu'un `Circle` par particule : on redessine tout à chaque image,
  sans avoir à garder le lien entre chaque particule et son cercle. La vue reste très courte (moins de 100 lignes).
- **Interfaces et lambdas** : `Border` est une interface fonctionnelle implémentée par des références
  de méthode ; la vue utilise des lambdas pour les touches, le modèle pour parcourir les particules.
- **Streams** : recherche d'une place libre (`noneMatch`) et somme des carrés des vitesses (`mapToDouble().sum()`).
- **Pas de `instanceof`**, aucune variable `static` modifiable : les seules variables `static` sont des
  constantes `private static final`.
