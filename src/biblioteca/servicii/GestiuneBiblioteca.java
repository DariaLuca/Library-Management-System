package biblioteca.servicii;

import biblioteca.exceptii.ValidareExceptie;
import biblioteca.model.Carte;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Clasa responsabila cu gestiunea colectiei de carti a bibliotecii,
 * incluzand operatii CRUD, persistenta datelor (serializare) si
 * generarea de rapoarte simple.
 * <p>
 * Utilizeaza doua structuri de colectie principale ({@code HashMap} si {@code List})
 * si doua structuri de date fundamentale (vector {@code int[]} si matrice {@code String[][]})
 * pentru stocarea si prelucrarea datelor.
 * </p>
 *
 */

public class GestiuneBiblioteca {
    // Colectia 1: HashMap pentru accces rapid (cheie: ISBN)
    private Map<String, Carte> colectieCartiMap = new HashMap<>();
    // Colectie 2: ArryList pentru a facilita iterarile/rapoartele
    private List<Carte> colectieCartiList = new ArrayList<>();

    // Vector 1 (Tip fundamental): Stocarea anilor de publicatie unici
    private int[] aniPublicatieUnici = new int[0];
    // Vector 2 (Tip fundamental): Matrice pentru categorii si autori
    private String[][] categoriiSiAutori; //Matrice (String[Colectie][Autor])

    private static final String FISIER_DATE = "biblioteca_data.bin"; //Fisier binar pentru serializare

    /**
     * Constructorul clasei {@code GestiuneBiblioteca}.
     * La initializare, incearca sa incarce datele despre carti
     * din fisierul binar specificat.
     */
    public GestiuneBiblioteca() {
        incarcaDate(); //Incarca datele la pornirea aplicatiei
    }

    // Salvarea datelor (Serializare - fisier binar)
    /**
     * Salveaza (serializeaza) colectia de carti ({@code colectieCartiList})
     * intr-un fisier binar ({@code biblioteca_data.bin}).
     * In caz de succes, afiseaza un mesaj in consola.
     */
    public void salveazaDate() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FISIER_DATE))) {
            oos.writeObject(colectieCartiList);
            System.out.println("✅ Datele au fost salvate cu succes in " + FISIER_DATE);
        } catch (IOException e) {
            System.err.println("❌ Eroare la salvarea datelor: " + e.getMessage());
        }
    }

    // Restaurarea datelor (Deserializarea - fisier binar)
    /**
     * Incarca (deserialieaza) colectia de carti din fisierul binar.
     * Dupa incarcare, actualizeaza atat {@code colectieCartiList} cat si
     * {@code colectieCartiMap}, apoi apeleaza {@code actualizeazaVectoriSiMatrici()}.
     * Daca fisierul nu exista sau apare o eroare, porneste cu o colectie goala.
     */
    @SuppressWarnings("unchecked") // Pentru cast-ul la List<Carte>
    private void incarcaDate() {
        File f = new File(FISIER_DATE);
        if (f.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FISIER_DATE))) {
                colectieCartiList = (List<Carte>) ois.readObject();
                // Actualizam HashMap-ul din lista incarcata
                colectieCartiMap = colectieCartiList.stream()
                        .collect(Collectors.toMap(Carte::getIsbn, carte -> carte));

                System.out.println("✅ Datele au fost incarcate din fisier (" + colectieCartiList.size() + " carti).");
                actualizeazaVectoriSiMatrici(); //Actualzam si structurile de date fundamentale
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("❌ Eroare la incarcarea datelor. Se porneste cu o colectie goala. " + e.getMessage());
                colectieCartiList = new ArrayList<>();
                colectieCartiMap = new HashMap<>();
            }
        } else {
            System.out.println("ℹ️ Fisierul de date nu exista. Se porneste cu o colectie noua.");
        }
    }

    //Metoda de Gestiune (CRUD)

    // Validarea datelor
    /**
     * Valideaza campurile unei carti inainte de a fi adaugata.
     * Verifica daca titlul, autorul si ISBN-ul sunt valide si daca
     * anul publicatiei se incadreaza intr-un interval rezonabil.
     *
     * @param carte Obiectul {@code Carte} de validat.
     * @throws ValidareExceptie Daca titlul, autorul sau ISBN-ul (unicitatea) sunt invalide.
     * @throws IllegalArgumentException Daca anul publicatiei este in afara intervalului valid (1800 - Anul Curent + 1).
     */
    private void valideazaCarte(Carte carte) throws ValidareExceptie, IllegalArgumentException {
        if (carte.getTitlu() == null || carte.getTitlu().trim().isEmpty()) {
            throw new ValidareExceptie("Titlul cartii nu poate fi gol.");
        }
        if (carte.getAutor() == null || carte.getAutor().trim().isEmpty()) {
            throw new ValidareExceptie("Numele autorului nu poate fi gol.");
        }
        if (carte.getAnPublicatie() < 1800 || carte.getAnPublicatie() > Calendar.getInstance().get(Calendar.YEAR) + 1) {
            // Exceptie standard de tip RuntimeException
            throw new IllegalArgumentException("Anul publicatiei este invalid.");
        }
        if (colectieCartiMap.containsKey(carte.getIsbn())) {
            throw new ValidareExceptie("O carte cu ISBN-ul" + carte.getIsbn() + " exista deja.");
        }
    }

    /**
     * Adauga o noua carte in biblioteca dupa ce trece de validare.
     * Cartea este adaugata atat in {@code colectieCartiList}, cat si in
     * {@code colectieCartiMap}.
     *
     * @param carte Obiectul {@code Carte} de adaugat.
     * @throws ValidareExceptie Daca validarea esueaza din cauza datelor lipsa/existente.
     * @throws IllegalArgumentException Daca anul publicatiei este invalid.
     */
    public void adaugaCarte(Carte carte) throws ValidareExceptie, IllegalArgumentException {
        valideazaCarte(carte);
        colectieCartiList.add(carte);
        colectieCartiMap.put(carte.getIsbn(), carte);
        actualizeazaVectoriSiMatrici();
        System.out.println("✔️ Cartea adaugata: " + carte.getTitlu());
    }

    /**
     * Cauta o carte in colectie folosind codul ISBN.
     *
     * @param isbn Codul ISBN al cartii cautate.
     * @return Obiectul {@code Carte} gasit sau {@code null} daca nu exista.
     */
    public Carte cautaCarteDupaISBN(String isbn) {
        return colectieCartiMap.get(isbn);
    }

    /**
     * Inregistreaza imprumutul unei carti daca aceasta exista si nu este deja imprumutata.
     *
     * @param isbn Codul ISBN al cartii de imprumutat.
     * @return {@code true} daca imprumutul a fost inregistrat cu succes, {@code false} altfel.
     */
    public boolean imprumutaCarte(String isbn) {
        Carte carte = cautaCarteDupaISBN(isbn);
        if (carte != null && !carte.isEsteImprumutata()) {
            carte.imprumuta();
            return true;
        }
        return false;
    }

    /**
     * Inregistreaza returnarea unei carti daca aceasta exista si este imprumutata.
     *
     * @param isbn Codul ISBN al cartii de returnat.
     * @return {@code true} daca returnarea a fost inregistrata cu succes, {@code false} altfel.
     */
    public boolean returneazaCarte(String isbn) {
        Carte carte = cautaCarteDupaISBN(isbn);
        if (carte != null && carte.isEsteImprumutata()) {
            carte.returneza();
            return true;
        }
        return false;
    }

    // Lucru cu vectori si matrici
    /**
     * Actualizeaza structurile de date fundamentale (vectorul de ani unici
     * si matricea categorii/autori) pe baza colectiei curente de carti.
     * Ar trebui apelata dupa orice modificare a colectiei principale (adaugare, stergere, incarcare).
     */
    public void actualizeazaVectoriSiMatrici() {
        // 1. Vector uni-dimensional (ani publicatie unici)
        Set<Integer> aniUnici = colectieCartiList.stream().map(Carte::getAnPublicatie).collect(Collectors.toSet());

        aniPublicatieUnici = aniUnici.stream().mapToInt(Integer::intValue).toArray();
        Arrays.sort(aniPublicatieUnici);

        // 2. Matrice bi-dimensioanla (categorii si autori)
        Map<String, Set<String>> autoriPeColectie = colectieCartiList.stream().collect(Collectors.groupingBy(Carte::getColectie, Collectors.mapping(Carte::getAutor, Collectors.toSet())));

        // Transpunem Map-ul in matrice bi-dimensionala String[][]
        categoriiSiAutori = new String[autoriPeColectie.size()][];
        int i = 0;
        for (Map.Entry<String, Set<String>> entry : autoriPeColectie.entrySet()) {
            String colecctie = entry.getKey();
            Set<String> autori = entry.getValue();

            //Coloana 1: Numele colectiei, Coloana 2-N: Autori
            String[] rand = new String[autori.size() + 1];
            rand[0] = colecctie;
            int j = 1;
            for (String autor : autori) {
                rand[j++] = autor;
            }
            categoriiSiAutori[i++] = rand;
        }
    }

    /**
     * Afiseaza in consola lista de ani de publicatie unici (din vectorul {@code aniPublicatieUnici})
     * si structura matriceala ({@code categoriiSiAutori}) care leaga colectiile de autori.
     */
    public void afiseazaAniUnici() {
        System.out.println("\n--- Ani de Publicatie Unici (Vector int[])---");
        if (aniPublicatieUnici.length == 0) {
            System.out.println("Nu exista carti in colectie.");
            return;
        }
        for (String[] rand : categoriiSiAutori) {
            System.out.print("Colectia: ** " + rand[0] +"** | Autori: ");
            for (int j = 1; j < rand.length; j++) {
                System.out.print(rand[j] + (j ==rand.length - 1 ? "" : ", "));
            }
            System.out.println();
        }
        System.out.println("----------------------------------------------");
    }

    // --- Interogari si Rapoarte ---
    /**
     * Returneaza o lista nemodificabila cu toate cartile din colectie.
     *
     * @return O lista read-only cu toate obiectele {@code Carte}.
     */
    public List<Carte> getToateCartile() {
        return Collections.unmodifiableList(colectieCartiList);
    }

    // Raport 1: Cartile unui anumit autor
    /**
     * Obtine o lista a cartilor scrise de un anumit autor (cautare case-insensitive).
     *
     * @param autor Numele autorului dupa care se filtreaza.
     * @return O lista de obiecte {@code Carte} corespunzatoare autorului.
     */
    public List<Carte> getCartiDupaAutor(String autor) {
        return colectieCartiList.stream().filter(c -> c.getAutor().equalsIgnoreCase(autor)).collect(Collectors.toList());
    }

    // Raport 2: Cartile dintr-o anumita colectie
    /**
     * Obtine o lista a cartilor care apartin unei anumite colectii (cautare case-insensitive).
     *
     * @param colectie Numele colectiei dupa care se filtreaza.
     * @return O lista de obiecte {@code Carte} din colectia specificata.
     */
    public List<Carte> getCartiDupaColectie(String colectie) {
        return colectieCartiList.stream().filter(c -> c.getColectie().equalsIgnoreCase(colectie)).collect(Collectors.toList());
    }

    // Raport 3: Cartile imprumutate la o anumita data
    /**
     * Obtine o lista a cartilor care au fost imprumutate {@code inainte} sau {@code la} o anumita data.
     * Se filtreaza doar cartile care sunt in prezent marcate ca fiind imprumutate.
     *
     * @param dataComparatie Data maxima (inclusiv) pana la care s-a efectuat imprumutul.
     * @return O lista de obiecte {@code Carte} imprumutate la sau inainte de data specificata.
     */
    public List<Carte> getCartiImprumutateLaData(Date dataComparatie) {
        // Vom filtra cartile imprumutate ianinte sau la data specificata
        Calendar calComparatie = Calendar.getInstance();
        calComparatie.setTime(dataComparatie);
        calComparatie.set(Calendar.HOUR_OF_DAY, 23); //Include toata ziua
        calComparatie.set(Calendar.MINUTE, 59);
        calComparatie.set(Calendar.SECOND, 59);

        return colectieCartiList.stream().filter(Carte::isEsteImprumutata).filter(c -> c.getDataImprumut() != null && c.getDataImprumut().before(calComparatie.getTime())).collect(Collectors.toList());
    }
}