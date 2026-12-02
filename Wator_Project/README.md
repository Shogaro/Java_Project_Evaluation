# Projet Wa-Tor

Une mer sans bord peuplée de thons (verts) et de requins (rouges). Les thons nagent et se
reproduisent, les requins les mangent, se reproduisent et meurent de faim : les deux populations
montent et descendent tour à tour. Le panneau de droite affiche le tour, les effectifs, les cases
vides et la courbe des 300 derniers tours.

## Lancer

```bash
mvn javafx:run
```

- **Espace** : pause / reprise
- **Échap** : quitter

Les tests (un par critère de validation du sujet) se lancent avec `mvn test`.

## Classes

### Paquetage `model` (aucun import JavaFX, aucune référence à `view`)

| Classe | Rôle |
|---|---|
| `Simulation` | Point d'entrée du modèle : la mer, le numéro du tour, le rythme de 10 tours par seconde, la pause et l'historique des 300 derniers relevés. |
| `Ocean` | La mer : une grille torique où chaque case est vide ou contient un seul animal ; elle place et déplace les animaux et fait jouer un tour dans un ordre tiré au hasard. |
| `Animal` | Classe abstraite commune aux animaux : position, compteur de reproduction et déroulement d'un tour (se déplacer, se reproduire, finir son tour). |
| `Tuna` | Un thon : nage vers une case vide au hasard, se reproduit tous les 3 tours. |
| `Shark` | Un requin : mange un thon voisin s'il y en a un, sinon nage ; se reproduit tous les 10 tours, meurt après 3 tours sans manger. |
| `Species` | Énumération des espèces et de la chaîne alimentaire (le requin mange le thon) ; sert d'étiquette pour compter et colorier. |
| `Census` | Le relevé d'un tour (record) : numéro du tour, effectif de chaque espèce, cases vides. |
| `Position` | Les coordonnées d'une case (record immuable). |
| `Direction` | Les quatre directions vers les cases voisines (haut, bas, gauche, droite). |

### Paquetage `view` (JavaFX, 250 lignes au total)

| Classe | Rôle |
|---|---|
| `Main` | Ouvre la fenêtre plein écran, calcule la taille de la grille, anime la simulation avec un `AnimationTimer` et transmet les touches. |
| `OceanView` | Dessine la mer sur un `Canvas` : fond bleu foncé, une case de 10 px colorée par animal. |
| `StatisticsPanel` | Le panneau de droite : libellés (tour, thons, requins, cases vides) et graphique des populations. |
| `Palette` | Les couleurs et les noms affichés de chaque espèce. |

`Launcher` (paquetage racine) lance l'application JavaFX ; il permet aussi le lancement depuis l'IDE.

## Choix de conception

- **Héritage et polymorphisme plutôt que des tests de type.** `Animal.act()` est une *méthode
  patron* : elle fixe l'ordre d'un tour (vieillir, se déplacer, se reproduire si l'animal a bougé
  et que c'est le moment, finir son tour) et appelle des méthodes que chaque espèce redéfinit :
  `move()`, `breedingPeriod()`, `newborn()` et `endTurn()` (seul le requin s'en sert, pour mourir
  de faim). La mer dit seulement « agis » à chaque animal ; elle ne demande jamais de quelle espèce
  il est. Il n'y a ni `instanceof`, ni `switch`, ni `if` sur le type.
- **Qui mange qui ?** Un requin ne demande pas « es-tu un thon ? ». C'est l'énumération `Species`
  qui décrit la chaîne alimentaire (`SHARK(TUNA)`) : `canEat()` cherche simplement dans cet ensemble.
  Ajouter une orque qui mange les requins demanderait une classe `Orca`, une ligne `ORCA(SHARK)` et
  une couleur dans `Palette`, sans modifier `Ocean`, `Simulation` ni le reste de la vue.
- **Une seule source de vérité pour les cases.** Seule `Ocean` modifie la grille. Elle refuse de
  placer un animal sur une case occupée (exception) : deux animaux ne peuvent donc jamais partager
  une case. Les méthodes qui modifient la mer ou un animal ne sont visibles que dans le paquetage
  `model`. La vue n'a accès qu'à des lectures : position et espèce d'un animal, relevés, listes non
  modifiables.
- **Chaque animal agit exactement une fois par tour.** Au début du tour, `Ocean` prend la liste des
  animaux présents et la mélange. Un animal mangé avant son tour est marqué mort et passe son tour ;
  un nouveau-né n'est pas dans la liste, il attend le tour suivant.
- **Mer sans bord** : les voisines sont calculées avec `Math.floorMod`, donc la colonne −1 devient la
  dernière colonne, et la ligne après la dernière devient la première.
- **Les nombres du sujet sont des constantes nommées, écrites une seule fois** : `Tuna.BREEDING_PERIOD`,
  `Shark.BREEDING_PERIOD`, `Shark.STARVATION_PERIOD`, `Simulation.INITIAL_TUNA_RATIO`,
  `INITIAL_SHARK_RATIO`, `TURNS_PER_SECOND`, `HISTORY_LENGTH`, et `Main.CELL_SIZE` pour les 10 px.
- **Le temps est géré par le modèle.** La vue passe à `Simulation.update()` le temps écoulé depuis
  l'image précédente ; la simulation joue un tour chaque fois qu'un dixième de seconde s'est
  accumulé. Après un gel de la fenêtre, elle ne joue pas une rafale de tours pour rattraper le retard.
- **Le hasard est injecté.** Un seul `Random`, passé à la création, sert au placement initial, à l'ordre
  des tours et au choix des cases. Avec une graine fixe, les tests sont reproductibles.
- **Streams et collections** : comptage des espèces avec `groupingBy` dans une `EnumMap`, parcours
  des cases avec `IntStream`, historique dans une `ArrayDeque` limitée à 300 relevés.
- **La vue reste petite.** Elle ne prend aucune décision : elle dessine ce que le modèle expose et
  transmet les touches. Les couleurs sont dans des `Map` immuables indexées par `Species`.

## Tests (`src/test`)

| Critère du sujet | Test |
|---|---|
| 30 % de thons, 3 % de requins au départ | `SimulationTest.atStartThirtyPercentTunasAndThreePercentSharks` |
| Jamais deux animaux dans la même case | `SimulationTest.neverTwoAnimalsInTheSameCell`, `OceanTest.twoAnimalsCannotShareACell` |
| Aucun animal n'agit deux fois dans un tour | `SimulationTest.everyAnimalActsExactlyOncePerTurnAndNewbornsWait` |
| Ordre tiré au hasard à chaque tour | `SimulationTest.theOrderOfActionIsDrawnAgainEachTurn` |
| Un animal qui sort par un bord réapparaît en face | `OceanTest.theOceanHasNoBorder`, `TunaTest.aTunaLeavingByTheLeftEdgeReappearsOnTheRight`, `SharkTest.aSharkLeavingByTheTopEdgeReappearsAtTheBottom` |
| Sans requins, les thons remplissent la mer | `SimulationTest.withoutSharksTunasEventuallyFillTheOcean` |
| Sans thons, les requins ont disparu après 3 tours | `SimulationTest.withoutTunasAllSharksAreGoneAfterThreeTurns` |
| Les populations montent et descendent tour à tour | `SimulationTest.withTheSubjectValuesBothPopulationsRiseAndFallInTurn` (un pic de requins entre deux pics de thons) |
| Thons + requins + vides = nombre de cases | `SimulationTest.tunasPlusSharksPlusEmptyCellsIsAlwaysTheNumberOfCells` |
| Règles du thon et du requin | `TunaTest`, `SharkTest` (déplacement, reproduction tous les 3 / 10 tours, chasse, famine) |
| 10 tours par seconde, pause, historique de 300 tours | `SimulationTest.tenTurnsPerSecond`, `pauseStopsTimeAndResumeRestartsIt`, `theHistoryKeepsTheLast300Turns` |
