package modele;
import java.util.ArrayList;
import java.util.List;

public class GrapheNonOriente<T> extends Graphe<T> {
    private List<Arc<T>> arbreCouvrant = new ArrayList<Arc<T>>();
    
    public GrapheNonOriente(int nbsommets) {
        super(nbsommets);
        this.estOriente = false;
        this.estPondere = false;
    }
    
    private int dfsConnexe(int s, boolean[] visite, int nbVisites) {
        Sommet<T> sommet = trouverSommet(s);
        if (sommet == null) return nbVisites;
        
        int index = sommets.indexOf(sommet);
        if (index < 0 || visite[index]) return nbVisites;
        
        visite[index] = true;
        nbVisites++;
        
        for (Sommet<T> voisin : getVoisins(sommet.getDonnee())) {
            nbVisites = dfsConnexe(voisin.getId(), visite, nbVisites);
        }
        return nbVisites;
    }
    
    private void empiler(int x, int[] pilch) {
        pilch[x] = pilch[0];
        pilch[0] = x;
    }
    
    public boolean estArbre() {
        int nbsom  = this.getOrdre();
        int nbarcs = this.matriceAdjacence[0][1] / 2;
        boolean connexe = estConnexe();
        
        System.out.println("=== DEBUG estArbre IHM ===");
        System.out.println("nbSommets = " + nbsom);
        System.out.println("nbArcs brut = " + this.matriceAdjacence[0][1]);
        System.out.println("nbArcs div2 = " + nbarcs);
        System.out.println("estConnexe = " + connexe);
        System.out.println("condition : " + nbarcs + " == " + (nbsom - 1));
        System.out.println("=========================");
        
        return connexe && nbarcs == nbsom - 1;
    } 
    
    public boolean estConnexe() {
        if (sommets.isEmpty()) return true;
        
        System.out.println("=== DEBUG estConnexe ===");
        System.out.println("Nb sommets : " + sommets.size());
        System.out.println("Premier sommet id : " + sommets.get(0).getId());
        for (int i = 0; i < sommets.size(); i++) {
            System.out.println("  sommet[" + i + "] id=" + sommets.get(i).getId());
        }
        
        boolean[] visite  = new boolean[sommets.size()];
        int nbVisites     = dfsConnexe(sommets.get(0).getId(), visite, 0);
        
        System.out.println("nbVisites = " + nbVisites);
        System.out.println("=======================");
        
        return nbVisites == sommets.size();
    }
    
    @Override
    public void ajouterArc(T donnee1, T donnee2) {
        super.ajouterArc(donnee1, donnee2);
        super.ajouterArc(donnee2, donnee1);
    }
    
    public int[] codagePrufer() throws Exception {
        if (!estArbre()) {
            throw new IllegalStateException(
                "le codage de prufer s'applique seulement aux arbres");
        }
        
        int nbSommet = this.matriceAdjacence[0][0];
        int[] pr     = new int[nbSommet - 1];
        pr[0]        = nbSommet - 2;
        
        int[] degre = new int[nbSommet + 1];
        for (int i = 1; i <= nbSommet; i++)
            for (int j = 1; j <= nbSommet; j++)
                if (this.matriceAdjacence[i][j] == 1) degre[i]++;
        
        int[][] copie = new int[nbSommet + 1][nbSommet + 1];
        for (int i = 1; i <= nbSommet; i++)
            for (int j = 1; j <= nbSommet; j++)
                copie[i][j] = this.matriceAdjacence[i][j];
        
        int[] idParIndex = new int[nbSommet + 1];
        for (int i = 0; i < sommets.size(); i++) {
            idParIndex[i + 1] = sommets.get(i).getId();
        }
        
        for (int i = 1; i <= nbSommet - 2; i++) {
            int s = 1;
            while (degre[idParIndex[s]] != 1) s++;
            int idS = idParIndex[s];
            
            int j = 1;
            while (copie[idS][idParIndex[j]] != 1) j++;
            int idJ = idParIndex[j];
            
            pr[i] = j;
            copie[idS][idJ] = 0;
            copie[idJ][idS] = 0;
            degre[idS]      = 0;
            degre[idJ]--;
        }
        
        return pr;
    }
    
    public void afficher() {
        int nbsom = this.getOrdre();
        System.out.println("Graphe non orienté");
        System.out.println("Sommets : " + nbsom);
        System.out.println("Arcs : " + (this.matriceAdjacence[0][1]));
        for (int i = 1; i <= nbsom; i++) {
            System.out.println("Sommet" + i + "-> voisins : ");
            int it = aps[i];
            int t  = fs[it];
            while (t > 0) {
                System.out.print(t + "");
                t = fs[++it];
            }
            System.out.println();
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Graphe non oriente [").append(getOrdre()).append("sommets]\n");
        for (int i = 1; i <= getOrdre(); i++) {
            sb.append(i).append("->");
            int it = aps[i];
            int t  = fs[it];
            while (t > 0) {
                sb.append(t).append(" ");
                t = fs[++it];
            }
            sb.append("\n");
        }
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception {
        // Simuler un arbre dessiné dans l'IHM
        // Les sommets ont des ids qui ne commencent pas forcément à 1
        GrapheNonOriente<Integer> g = new GrapheNonOriente<>(5);
        
        g.ajouterSommet(1);
        g.ajouterSommet(2);
        g.ajouterSommet(3);
        g.ajouterSommet(4);
        g.ajouterSommet(5);
        
        g.ajouterArc(1, 2);
        g.ajouterArc(1, 3);
        g.ajouterArc(2, 4);
        g.ajouterArc(2, 5);
        
        System.out.println("nbSommets = " + g.getOrdre());
        System.out.println("nbArcs brut = " + g.getMatriceAdjacence()[0][1]);
        System.out.println("nbArcs div2 = " + g.getMatriceAdjacence()[0][1] / 2);
        System.out.println("estConnexe = " + g.estConnexe());
        System.out.println("estArbre = " + g.estArbre());
        
        int[] code = g.codagePrufer();
        System.out.print("Code Prüfer : [");
        for (int i = 1; i < code.length; i++) {
            System.out.print(code[i]);
            if (i < code.length - 1) System.out.print(", ");
        }
        System.out.println("]");
    }
    
}