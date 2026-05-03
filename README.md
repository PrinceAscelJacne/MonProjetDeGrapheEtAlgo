 MonProjetDeGrapheEtAlgo 

Ce projet est une application Java qui permet de créer, visualiser et analyser des graphes à travers une interface graphique. L'idée est simple : vous dessinez un graphe en cliquant sur l'écran, vous choisissez un algorithme, et l'application vous affiche le résultat.

Ce que vous pouvez faire:

Vous commencez par définir votre graphe. Vous pouvez choisir s'il est orienté ou non, pondéré ou non, puis ajouter des sommets et des arcs directement à la souris. Si vous préférez, vous pouvez aussi charger un graphe depuis un fichier texte, ou en générer un aléatoirement. À tout moment, vous pouvez sauvegarder votre travail et le reprendre plus tard.

Une fois votre graphe construit, vous accédez à un panneau d'algorithmes. Vous y trouverez Dijkstra pour le plus court chemin entre deux sommets, Dantzig pour les plus courts chemins entre tous les couples, Tarjan pour détecter les composantes fortement connexes, Kruskal pour l'arbre couvrant minimal, ainsi que des outils plus simples comme le calcul des rangs, la vérification de connexité, ou le codage de Prüfer pour les arbres.

Le projet inclut aussi un module d'ordonnancement : vous saisissez des tâches avec leurs durées et leurs antécédents, et l'application calcule les dates au plus tôt et au plus tard, identifie le chemin critique, et affiche le tout sous forme de diagramme de Gantt.

Enfin, une fonctionnalité un peu à part simule le réseau RER de Paris. Vingt-quatre stations, quatre lignes (A, B, D et E), et vous pouvez demander le trajet le plus rapide entre deux stations. L'application vous propose aussi des alternatives : un trajet sur une seule ligne, ou un trajet via une correspondance imposée.

 Comment lancer le projet:

Il vous faut Java 11 ou une version plus récente. Si vous utilisez Eclipse, il suffit d'importer le dossier du projet et de lancer `Application.java`. Si vous travaillez en ligne de commande, assurez-vous que le fichier `module-info.java` contient bien les deux lignes suivantes, sans quoi l'interface graphique ne s'affichera pas :

```java
module MonProjetDeGrapheEtAlgo {
    requires java.desktop;
    requires java.logging;
}
```

Organisation du code:

Le code est organisé en trois couches. Le package `modele` contient toute la logique : les classes `Graphe`, `Sommet`, `Arc`, les quatre variantes de graphes, le gestionnaire singleton qui conserve le graphe courant et son historique, et les algorithmes eux-mêmes. Le package `vue` regroupe toutes les fenêtres et panneaux Swing. Le package `main` contient les points d'entrée, avec une version graphique et une version console.

---

Projet réalisé dans le cadre d'un cours d'algorithmique — IUT Informatique, Université de Haute-Alsace.*
