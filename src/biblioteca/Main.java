package biblioteca;

import biblioteca.servicii.GestiuneBiblioteca;
import biblioteca.ui.MeniuConsola;

public class Main {
    public static void main(String[] args) {
        // Creeaza instanta GestiuneBiblioteca (care incarca automat datele din fisier)
        GestiuneBiblioteca gestiune = new GestiuneBiblioteca();

        // Porneste aplicatia in modul consola cu meniu
        MeniuConsola meniu = new MeniuConsola(gestiune);
        meniu.afiseazaMeniu();

        // Nota: Salvarea datelor se face in MeniuConsola la selectarea optiunii de Iesire (0).
    }
}
