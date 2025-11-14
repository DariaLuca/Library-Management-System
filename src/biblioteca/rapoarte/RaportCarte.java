package biblioteca.rapoarte;

import biblioteca.model.Carte;
import java.util.List;

public class RaportCarte {

    public static void afiseazaRapoarte(String titluRaport, List<Carte> carti) {
        System.out.println("\n=============================================");
        System.out.println("RAPORT: " + titluRaport.toUpperCase());
        System.out.println("Numar total de carti: "  + carti.size());
        System.out.println("---------------------------------------------");

        if (carti.isEmpty()) {
            System.out.println("Nu s-au gasit carti care sa corespunda criteriilor.");
        } else {
            for (Carte c : carti) {
                System.out.println(c);
            }
        }
        System.out.println("=============================================");
    }
}
