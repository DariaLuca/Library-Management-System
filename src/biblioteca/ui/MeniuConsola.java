package biblioteca.ui;

import biblioteca.exceptii.ValidareExceptie;
import biblioteca.model.Carte;
import biblioteca.rapoarte.RaportCarte;
import biblioteca.servicii.GestiuneBiblioteca;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class MeniuConsola {
    private GestiuneBiblioteca gestiune;
    private Scanner scanner;

    public MeniuConsola(GestiuneBiblioteca gestiune) {
        this.gestiune = gestiune;
        this.scanner = new Scanner(System.in);
    }

    public void afiseazaMeniu() {
        int optiune = -1;
        do {
            System.out.println("\n\n=== Meniu Gestiune Biblioteca ===");
            System.out.println("1. Adauga o carte noua");
            System.out.println("2. Afiseaza toate cartile");
            System.out.println("3. Imprumuta o carte");
            System.out.println("4. Returneaza o carte");
            System.out.println("5. Rapoarte (Cautare)");
            System.out.println("6. Demonstratie Vectori/Matrice");
            System.out.println("7. Deschideti Interfata Grafica (Swing - Adaugare)");
            System.out.println("0. Iesire (Salvare date)");
            System.out.print("Alegeti o optiune: ");

            try {
                String input = scanner.nextLine();
                optiune = Integer.parseInt(input);

                switch (optiune) {
                    case 1:
                        adaugaCarteConsola();
                        break;
                    case 2:
                        afiseazaToateCartile();
                        break;
                    case 3:
                        gestiuneImprumutReturnare(true);
                        break;
                    case 4:
                        gestiuneImprumutReturnare(false);
                        break;
                    case 5:
                        meniuRapoarte();
                        break;
                    case 6:
                        gestiune.afiseazaAniUnici();
                        // gestiune.afiseazaMatriceCategoriiAutori();
                        break;
                    case 7:
                        new InterfataSwing(gestiune);
                        break;
                    case 0:
                        System.out.println("Se salveaza datele si se inchide aplicatia...");
                        gestiune.salveazaDate();
                        break;
                    default:
                        System.out.println("Optiune invalida. Va rugam reincercati.");
                }
            } catch (NumberFormatException e) {
                System.err.println("Eroare: Introduceti doar cifre pentru optiune.");
            } catch (Exception e) {
                System.err.println("A aparut o eroare neasteptata: " + e.getMessage());
            }

        } while (optiune != 0);
    }

    // --- Functii de I/O si Validare ---

    private void adaugaCarteConsola() {
        try {
            System.out.print("ISBN (ex: 978-0131103627): ");
            String isbn = scanner.nextLine().trim();
            System.out.print("Titlu: ");
            String titlu = scanner.nextLine().trim();
            System.out.print("Autor: ");
            String autor = scanner.nextLine().trim();
            System.out.print("An Publicatie: ");
            int anPublicatie = Integer.parseInt(scanner.nextLine());
            System.out.print("Colectie (Ex: Informatica, Fictiune): ");
            String colectie = scanner.nextLine().trim();

            Carte carteNoua = new Carte(titlu, autor, anPublicatie, colectie, isbn);
            gestiune.adaugaCarte(carteNoua);
        } catch (NumberFormatException e) {
            System.err.println("❌ Eroare de format: Anul publicatiei trebuie sa fie un numar.");
        } catch (ValidareExceptie | IllegalArgumentException e) {
            System.err.println("❌ Eroare de validare: " + e.getMessage());
        }
    }

    private void afiseazaToateCartile() {
        System.out.println("\n--- Lista Tuturor Cartilor ---");
        List<Carte> carti = gestiune.getToateCartile();
        if (carti.isEmpty()) {
            System.out.println("Biblioteca este momentan goala.");
            return;
        }
        for (Carte carte : carti) {
            System.out.println(carte);
        }
    }

    private void gestiuneImprumutReturnare(boolean isImprumut) {
        String actiune = isImprumut ? "Imprumutati" : "Returnati";
        System.out.print("Introduceti ISBN-ul cartii pe care doriti sa o " + actiune + ": ");
        String isbn = scanner.nextLine().trim();

        boolean succes;
        if (isImprumut) {
            succes = gestiune.imprumutaCarte(isbn);
        } else {
            succes = gestiune.returneazaCarte(isbn);
        }

        if (succes) {
            System.out.println("✔️ Cartea cu ISBN-ul " + isbn + " a fost " + actiune.toLowerCase() + "a.");
        } else {
            Carte carte = gestiune.cautaCarteDupaISBN(isbn);
            if (carte == null) {
                System.err.println("❌ Eroare: Nu exista nicio carte cu acest ISBN.");
            } else if (isImprumut && carte.isEsteImprumutata()) {
                System.err.println("❌ Eroare: Cartea este deja imprumutata.");
            } else if (!isImprumut && !carte.isEsteImprumutata()) {
                System.err.println("❌ Eroare: Cartea nu este imprumutata, deci nu poate fi returnata.");
            }
        }
    }

    // --- Meniu Rapoarte ---

    private void meniuRapoarte() {
        int optiune = -1;
        do {
            System.out.println("\n--- Meniu Rapoarte ---");
            System.out.println("1. Carti dupa Autor");
            System.out.println("2. Carti dupa Colectie");
            System.out.println("3. Carti imprumutate la o anumita Data");
            System.out.println("0. Inapoi la Meniul Principal");
            System.out.print("Alegeti o optiune: ");

            try {
                String input = scanner.nextLine();
                optiune = Integer.parseInt(input);

                switch (optiune) {
                    case 1:
                        System.out.print("Introduceti numele Autorului: ");
                        String autor = scanner.nextLine().trim();
                        List<Carte> cartiAutor = gestiune.getCartiDupaAutor(autor);
                        RaportCarte.afiseazaRapoarte("Carti de " + autor, cartiAutor);
                        break;
                    case 2:
                        System.out.print("Introduceti numele Colectiei: ");
                        String colectie = scanner.nextLine().trim();
                        List<Carte> cartiColectie = gestiune.getCartiDupaColectie(colectie);
                        RaportCarte.afiseazaRapoarte("Carti din Colectia " + colectie, cartiColectie);
                        break;
                    case 3:
                        raportCartiImprumutateLaData();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Optiune invalida.");
                }
            } catch (NumberFormatException e) {
                System.err.println("Eroare: Introduceti doar cifre pentru optiune.");
            }
        } while (optiune != 0);
    }

    private void raportCartiImprumutateLaData() {
        System.out.print("Introduceti data de comparatie (dd.MM.yyyy): ");
        String dataStr = scanner.nextLine().trim();
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");
        try {
            Date dataComparatie = formatter.parse(dataStr);
            List<Carte> cartiImprumutate = gestiune.getCartiImprumutateLaData(dataComparatie);
            RaportCarte.afiseazaRapoarte("Carti imprumutate pana la data " + dataStr, cartiImprumutate);
        } catch (ParseException e) {
            System.err.println("❌ Eroare de format: Data trebuie sa fie in formatul dd.MM.yyyy.");
        }
    }
}

