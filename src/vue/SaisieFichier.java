package vue;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import modele.GestionnaireGraphe;
import modele.Graphe;
import modele.GrapheNonOriente;
import modele.GrapheNonOrientePondere;
import modele.GrapheOriente;
import modele.GrapheOrientePondere;

/**
 * SaisieFichier (vue) — Lecture / écriture de graphes via fichier.
 *
 * Cette classe est un utilitaire de la couche VUE qui sert de pont
 * entre le système de fichiers et le modèle. Elle s'appuie sur les
 * méthodes Graphe.charger() et Graphe.sauvegarder() existantes.
 *
 * Format de fichier (identique à celui produit par Graphe.sauvegarder()) :
 *
 *   Ligne 0  : Type;Oriente;Pondere;nbSom;nbArc
 *              ex : Integer;true;false;5;4
 *   Ligne 1  : sommets séparés par ';'
 *              ex : 1;2;3;4;5;
 *   Ligne 2  : "FS"
 *   Ligne 3  : valeurs de FS séparées par ';'
 *   Ligne 4  : "APS"
 *   Ligne 5  : valeurs de APS séparées par ';'
 *   Ligne 6  : "MATRICE D'ADJACENCE"
 *   Lignes 7+: lignes de la matrice (n+1 lignes)
 *   Si pondéré : ligne vide puis "MATRICE DES POIDS" puis n+1 lignes
 *
 * Exemple d'utilisation :
 *   SaisieFichier sf = new SaisieFichier("monGraphe.txt");
 *   Graphe<?> g = sf.construireGraphe();        // lit et enregistre
 *   sf.ecrireGraphe(autreGraphe);                // sauvegarde
 */
public class SaisieFichier {

    private String cheminFichier;

    public SaisieFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    // -------------------------------------------------------------------------
    // construireGraphe — lit le fichier, crée le bon type de graphe,
    // appelle Graphe.charger() et l'enregistre comme graphe courant
    // -------------------------------------------------------------------------
    public Graphe<?> construireGraphe() {
        try {
            // 1) Lire les métadonnées (1ère ligne) pour connaître le type
            String[] donnees = Graphe.donneesGraphe(cheminFichier);

            if (donnees == null || donnees.length < 5) {
                System.err.println("Format invalide : entête manquante.");
                return null;
            }

            // 2) Créer le bon type de graphe (Integer/String x Orienté/NonOr x Pondéré/Non)
            Graphe<?> graphe = Graphe.typeGraphe(donnees);
            if (graphe == null) {
                System.err.println("Type de graphe introuvable dans : " + cheminFichier);
                return null;
            }

            // 3) Charger le contenu (FS, APS, matrice, poids éventuels)
            graphe.charger(cheminFichier);

            // 4) L'enregistrer comme graphe courant
            GestionnaireGraphe.getInstance().setGrapheCourant(graphe);

            System.out.println("Graphe charge depuis : " + cheminFichier);
            return graphe;

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de " + cheminFichier
                + " : " + e.getMessage());
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // ecrireGraphe — sauvegarde un graphe dans le fichier
    // -------------------------------------------------------------------------
    public void ecrireGraphe(Graphe<?> graphe) {
        if (graphe == null) {
            System.err.println("Aucun graphe a ecrire.");
            return;
        }

        try {
            graphe.sauvegarder(cheminFichier);
            System.out.println("Graphe sauvegarde dans : " + cheminFichier);
        } catch (Exception e) {
            System.err.println("Erreur sauvegarde : " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // listerFichiersDisponibles — retourne la liste des .txt dans ressources/
    // (utile pour l'interface)
    // -------------------------------------------------------------------------
    public static List<String> listerFichiersDisponibles() {
        List<String> resultats = new ArrayList<>();
        Path dossier = Path.of(System.getProperty("user.dir"), "src", "ressources");

        try {
            if (Files.exists(dossier) && Files.isDirectory(dossier)) {
                Files.list(dossier)
                     .filter(p -> p.toString().toLowerCase().endsWith(".txt"))
                     .forEach(p -> resultats.add(p.getFileName().toString()));
            }
        } catch (IOException e) {
            System.err.println("Impossible de lister les fichiers : " + e.getMessage());
        }

        return resultats;
    }

    // -------------------------------------------------------------------------
    // exporterTexteSimple — export "humanly readable" pour debug ou rapport
    // (différent du format de sauvegarde, ne se relit pas)
    // -------------------------------------------------------------------------
    public void exporterTexteSimple(Graphe<?> graphe, String cheminCible) {
        if (graphe == null) return;

        Path path = Path.of(System.getProperty("user.dir"), "src", "ressources", cheminCible);

        try (BufferedWriter w = new BufferedWriter(new FileWriter(path.toString()))) {
            w.write("=== Graphe ===");                                                 w.newLine();
            w.write("Type      : " + (graphe.isEstOriente() ? "Oriente" : "Non oriente")
                  + (graphe.isEstPondere() ? " pondere" : " non pondere"));            w.newLine();
            w.write("Sommets   : " + graphe.getSommets().size());                      w.newLine();
            w.write("Arcs      : " + graphe.getArcs().size());                         w.newLine();
            w.newLine();

            w.write("--- Liste des sommets ---");                                      w.newLine();
            for (int i = 0; i < graphe.getSommets().size(); i++) {
                w.write("  " + (i+1) + " : " + graphe.getSommets().get(i).getDonnee());
                w.newLine();
            }

            w.newLine();
            w.write("--- Liste des arcs ---");                                         w.newLine();
            for (modele.Arc<?> a : graphe.getArcs()) {
                String fleche = graphe.isEstOriente() ? " -> " : " -- ";
                String poids  = graphe.isEstPondere() ? "  (poids=" + a.getPoids() + ")" : "";
                w.write("  " + a.getSource().getDonnee() + fleche
                      + a.getDestination().getDonnee() + poids);
                w.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erreur export : " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------
    public String getCheminFichier()              { return cheminFichier; }
    public void   setCheminFichier(String chemin) { this.cheminFichier = chemin; }
}  